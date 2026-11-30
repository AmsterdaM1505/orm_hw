package ru.ormcourse.academy;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Persistence;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;
import ru.ormcourse.academy.dto.AccountData.NewUser;
import ru.ormcourse.academy.dto.AccountData.ProfileInput;
import ru.ormcourse.academy.dto.AccountData.UserUpdate;
import ru.ormcourse.academy.dto.CatalogData.CourseInput;
import ru.ormcourse.academy.dto.CatalogData.LessonInput;
import ru.ormcourse.academy.dto.CatalogData.MaterialInput;
import ru.ormcourse.academy.dto.CatalogData.ModuleInput;
import ru.ormcourse.academy.dto.CatalogData.ReviewInput;
import ru.ormcourse.academy.dto.CatalogData.SessionInput;
import ru.ormcourse.academy.dto.LearningData.AssignmentInput;
import ru.ormcourse.academy.dto.LearningData.GradeInput;
import ru.ormcourse.academy.dto.LearningData.SubmissionInput;
import ru.ormcourse.academy.dto.QuizData.AttemptInput;
import ru.ormcourse.academy.dto.QuizData.OptionInput;
import ru.ormcourse.academy.dto.QuizData.QuestionInput;
import ru.ormcourse.academy.dto.QuizData.QuizInput;
import ru.ormcourse.academy.entity.Course;
import ru.ormcourse.academy.entity.EnrollmentStatus;
import ru.ormcourse.academy.entity.QuestionType;
import ru.ormcourse.academy.entity.Role;
import ru.ormcourse.academy.repository.CategoryRepository;
import ru.ormcourse.academy.repository.CourseRepository;
import ru.ormcourse.academy.repository.TagRepository;
import ru.ormcourse.academy.repository.UserRepository;
import ru.ormcourse.academy.service.AccountService;
import ru.ormcourse.academy.service.AssignmentService;
import ru.ormcourse.academy.service.ClassificationService;
import ru.ormcourse.academy.service.ContentService;
import ru.ormcourse.academy.service.CourseService;
import ru.ormcourse.academy.service.EnrollmentService;
import ru.ormcourse.academy.service.PlatformException;
import ru.ormcourse.academy.service.QuizService;
import ru.ormcourse.academy.service.ReviewService;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "academy.demo=true")
@ActiveProfiles("test")
@AutoConfigureMockMvc
class PlatformIntegrationTest {
    @Autowired AccountService accounts;
    @Autowired AssignmentService assignments;
    @Autowired ClassificationService classification;
    @Autowired ContentService content;
    @Autowired CourseService courses;
    @Autowired EnrollmentService enrollments;
    @Autowired QuizService quizzes;
    @Autowired ReviewService reviews;
    @Autowired CategoryRepository categoryRepository;
    @Autowired CourseRepository courseRepository;
    @Autowired TagRepository tagRepository;
    @Autowired UserRepository userRepository;
    @Autowired TransactionTemplate transactions;
    @Autowired EntityManager entityManager;
    @Autowired JdbcTemplate jdbc;
    @Autowired MockMvc mvc;

    @Test
    void createsAllMappedTablesAndLoadsDemoData() {
        assertThat(entityManager.getMetamodel().getEntities()).hasSize(17);
        assertThat(jdbc.queryForList("""
                select lower(table_name) from information_schema.tables where lower(table_schema) = 'public'
                """, String.class)).contains("users", "profiles", "courses", "categories", "tags", "course_tags",
                "course_modules", "lessons", "lesson_materials", "class_sessions", "enrollments", "assignments",
                "submissions", "quizzes", "quiz_questions", "answer_options", "quiz_submissions", "course_reviews");
        long courseId = courses.list().stream().filter(course -> course.title().equals("Основы ORM и Hibernate"))
                .findFirst().orElseThrow().id();
        long studentId = userRepository.findByEmail("anna@example.test").orElseThrow().getId();
        assertThat(courses.details(courseId).modules()).hasSize(2);
        assertThat(content.sessions(courseId)).hasSize(1);
        assertThat(assignments.studentSubmissions(studentId)).singleElement().satisfies(work -> {
            assertThat(work.score()).isEqualTo(9);
            assertThat(work.feedback()).isNotBlank();
        });
        assertThat(quizzes.forStudent(studentId)).singleElement().satisfies(attempt ->
                assertThat(attempt.score()).isEqualTo(2));
    }

    @Test
    void cascadesPersistFromCourseToModulesAndLessons() {
        Fixture fixture = fixture();
        long id = transactions.execute(status -> {
            var category = categoryRepository.getReferenceById(fixture.categoryId());
            var teacher = userRepository.getReferenceById(fixture.teacherId());
            Course course = new Course("Каскад", "Структура целиком", category, teacher);
            course.addModule("Первый модуль", "Тема", 1).addLesson("Урок", "Содержание", 1);
            return courseRepository.saveAndFlush(course).getId();
        });
        assertThat(courses.details(id).modules()).singleElement().satisfies(module ->
                assertThat(module.lessons()).extracting(lesson -> lesson.title()).containsExactly("Урок"));
    }

    @Test
    void lazyCollectionFailsOutsideSessionWhileDtoRemainsUsable() {
        Fixture fixture = fixture();
        Course detached = courseRepository.findById(fixture.courseId()).orElseThrow();
        assertThat(Persistence.getPersistenceUtil().isLoaded(detached, "modules")).isFalse();
        assertThatThrownBy(() -> detached.getModules().size()).isInstanceOf(LazyInitializationException.class);
        var details = courses.details(fixture.courseId());
        assertThat(details.modules().get(0).lessons()).hasSize(1);
    }

    @Test
    void sortsModulesAndLessonsAndPersistsCourseAndContentUpdates() {
        Fixture fixture = fixture();
        long newTeacherId = user(Role.TEACHER);
        long tagId = classification.addTag("Hibernate " + UUID.randomUUID()).id();
        courses.update(fixture.courseId(), new CourseInput("Обновлённый курс", "Новое описание",
                fixture.categoryId(), newTeacherId, Set.of(tagId)));
        content.addModule(fixture.courseId(), new ModuleInput("Второй модуль", "", 2));
        content.addLesson(fixture.moduleId(), new LessonInput("Второй урок", "Текст", 2));
        content.updateLesson(fixture.lessonId(), new LessonInput("Первый урок", "Обновлённый текст", 1));
        var result = courses.details(fixture.courseId());
        assertThat(result.course().description()).isEqualTo("Новое описание");
        assertThat(result.course().teacher().id()).isEqualTo(newTeacherId);
        assertThat(result.course().tags()).extracting(tag -> tag.id()).containsExactly(tagId);
        assertThat(result.modules()).extracting(module -> module.module().position()).containsExactly(1, 2);
        assertThat(result.modules().get(0).lessons()).extracting(lesson -> lesson.title(), lesson -> lesson.content())
                .containsExactly(tuple("Первый урок", "Обновлённый текст"), tuple("Второй урок", "Текст"));
    }

    @Test
    void supportsProfileCrudAndEnforcesUniqueEmail() {
        String email = "student-" + UUID.randomUUID() + "@example.test";
        long id = accounts.create(new NewUser("Студент", email, Role.STUDENT)).id();
        assertThatThrownBy(() -> accounts.create(new NewUser("Дубль", email.toUpperCase(java.util.Locale.ROOT),
                Role.STUDENT))).isInstanceOf(PlatformException.class).hasMessageContaining("email");
        accounts.update(id, new UserUpdate("Новое имя", email));
        assertThat(accounts.get(id).name()).isEqualTo("Новое имя");
        long profileId = accounts.updateProfile(id, new ProfileInput("Первая версия", null)).id();
        accounts.updateProfile(id, new ProfileInput("Новая версия", "https://example.test/avatar.png"));
        assertThat(accounts.profile(id).id()).isEqualTo(profileId);
        assertThat(accounts.profile(id).bio()).isEqualTo("Новая версия");
        accounts.removeProfile(id);
        assertThatThrownBy(() -> accounts.profile(id)).isInstanceOf(PlatformException.class);
        accounts.updateProfile(id, new ProfileInput("Новый профиль", null));
        accounts.delete(id);
        assertThat(count("profiles", "user_id", id)).isZero();
    }

    @Test
    void supportsEnrollmentListsStatusAndWithdrawal() {
        Fixture f = fixture();
        long student = user(Role.STUDENT);
        enrollments.enroll(f.courseId(), student);
        assertThat(enrollments.forCourse(f.courseId())).extracting(enrollment -> enrollment.studentId())
                .containsExactly(student);
        assertThat(enrollments.forStudent(student)).extracting(enrollment -> enrollment.courseId())
                .containsExactly(f.courseId());
        enrollments.updateStatus(f.courseId(), student, EnrollmentStatus.COMPLETED);
        assertThat(enrollments.get(f.courseId(), student).status()).isEqualTo(EnrollmentStatus.COMPLETED);
        enrollments.withdraw(f.courseId(), student);
        assertThat(enrollments.forStudent(student)).isEmpty();
    }

    @Test
    void rejectsDuplicateEnrollmentAndEnforcesUniquenessInDatabase() {
        Fixture f = fixture();
        long student = user(Role.STUDENT);
        enrollments.enroll(f.courseId(), student);
        assertThatThrownBy(() -> enrollments.enroll(f.courseId(), student))
                .isInstanceOf(PlatformException.class).hasMessageContaining("уже записан");
        assertThatThrownBy(() -> jdbc.update("""
                insert into enrollments (course_id, student_id, enrolled_at, status)
                values (?, ?, current_timestamp, 'ACTIVE')
                """, f.courseId(), student)).isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> enrollments.enroll(f.courseId(), f.teacherId()))
                .isInstanceOf(PlatformException.class).hasMessageContaining("STUDENT");
    }

    @Test
    void admitsOneSubmissionAndPersistsGrade() {
        Fixture f = fixture();
        long student = enrollStudent(f);
        long assignment = assignment(f, future());
        assertThat(assignments.studentAssignments(student)).extracting(view -> view.id()).containsExactly(assignment);
        long submission = assignments.submit(assignment, new SubmissionInput(student, "Текст решения")).id();
        assertThat(assignments.submission(submission).score()).isNull();
        assertThatThrownBy(() -> assignments.submit(assignment, new SubmissionInput(student, "Второй ответ")))
                .isInstanceOf(PlatformException.class).hasMessageContaining("уже сдал");
        assignments.grade(submission, new GradeInput(f.teacherId(), 9, "Хорошая работа"));
        assertThat(assignments.submissions(assignment)).extracting(view -> view.score(), view -> view.feedback())
                .containsExactly(tuple(9, "Хорошая работа"));
        assertThat(assignments.studentSubmissions(student)).extracting(view -> view.id()).containsExactly(submission);
        assertThatThrownBy(() -> assignments.update(assignment,
                new AssignmentInput(f.teacherId(), "Задание", "Текст", future(), 8)))
                .isInstanceOf(PlatformException.class).hasMessageContaining("ниже");
    }

    @Test
    void rejectsLateWorkAndInvalidGrading() {
        Fixture f = fixture();
        long student = enrollStudent(f);
        long late = assignment(f, Instant.now().minusSeconds(60));
        assertThatThrownBy(() -> assignments.submit(late, new SubmissionInput(student, "Опоздал")))
                .isInstanceOf(PlatformException.class).hasMessageContaining("истёк");
        long active = assignment(f, future());
        assertThatThrownBy(() -> assignments.submit(active, new SubmissionInput(user(Role.STUDENT), "Ответ")))
                .isInstanceOf(PlatformException.class).hasMessageContaining("записан");
        long submission = assignments.submit(active, new SubmissionInput(student, "В срок")).id();
        assertThatThrownBy(() -> assignments.grade(submission, new GradeInput(user(Role.TEACHER), 8, null)))
                .isInstanceOf(PlatformException.class).hasMessageContaining("этого курса");
        assertThatThrownBy(() -> assignments.grade(submission, new GradeInput(f.teacherId(), 11, null)))
                .isInstanceOf(PlatformException.class).hasMessageContaining("от 0 до 10");
        assertThat(assignments.submission(submission).score()).isNull();
    }

    @Test
    void savesQuizResultsAndPreventsQuestionEditsAfterAttempts() {
        Fixture f = fixture();
        long student = enrollStudent(f);
        var quiz = quizzes.create(f.moduleId(), quizInput(f));
        var question = quiz.questions().get(0);
        var correctIds = Set.of(question.options().get(0).id(), question.options().get(1).id());
        var result = quizzes.take(quiz.id(), new AttemptInput(student, Map.of(question.id(), correctIds)));
        assertThat(result.score()).isEqualTo(1);
        assertThat(result.questionCount()).isEqualTo(1);
        assertThat(quizzes.forQuiz(quiz.id())).extracting(attempt -> attempt.id()).containsExactly(result.id());
        assertThat(quizzes.forStudent(student)).extracting(attempt -> attempt.id()).containsExactly(result.id());
        assertThatThrownBy(() -> quizzes.update(quiz.id(), quizInput(f))).isInstanceOf(PlatformException.class)
                .hasMessageContaining("уже проходили");
    }

    @Test
    void replacesQuizQuestionsBeforeFirstAttempt() {
        Fixture f = fixture();
        var quiz = quizzes.create(f.moduleId(), quizInput(f));
        long oldQuestionId = quiz.questions().get(0).id();
        var updated = quizzes.update(quiz.id(), new QuizInput(f.teacherId(), "Новый тест", List.of(
                new QuestionInput("Новый вопрос", QuestionType.SINGLE_CHOICE,
                        List.of(new OptionInput("Да", true), new OptionInput("Нет", false))))));
        assertThat(updated.title()).isEqualTo("Новый тест");
        assertThat(quizzes.get(quiz.id()).questions()).extracting(question -> question.prompt())
                .containsExactly("Новый вопрос");
        assertThat(count("quiz_questions", "id", oldQuestionId)).isZero();
        assertThat(count("answer_options", "question_id", oldQuestionId)).isZero();
    }

    @Test
    void deletesCourseGraphButPreservesSharedEntities() {
        Fixture f = fixture();
        long student = enrollStudent(f);
        long tagId = classification.addTag("Тег " + UUID.randomUUID()).id();
        courses.update(f.courseId(), new CourseInput("Курс", "", f.categoryId(), f.teacherId(), Set.of(tagId)));
        var material = content.addMaterial(f.lessonId(), new MaterialInput("Документация", "https://example.test/orm"));
        var session = content.addSession(f.courseId(), new SessionInput("Занятие", future(),
                future().plusSeconds(3600), null));
        long assignment = assignment(f, future());
        long work = assignments.submit(assignment, new SubmissionInput(student, "Решение")).id();
        long quiz = quizzes.create(f.moduleId(), quizInput(f)).id();
        long attempt = quizzes.take(quiz, new AttemptInput(student, Map.of())).id();
        long review = reviews.create(f.courseId(), student, new ReviewInput(5, "Хороший курс")).id();
        courses.delete(f.courseId());

        assertThat(count("course_modules", "id", f.moduleId())).isZero();
        assertThat(count("lessons", "id", f.lessonId())).isZero();
        assertThat(count("lesson_materials", "id", material.id())).isZero();
        assertThat(count("class_sessions", "id", session.id())).isZero();
        assertThat(count("enrollments", "course_id", f.courseId())).isZero();
        assertThat(count("assignments", "id", assignment)).isZero();
        assertThat(count("submissions", "id", work)).isZero();
        assertThat(count("quiz_questions", "quiz_id", quiz)).isZero();
        assertThat(count("quiz_submissions", "id", attempt)).isZero();
        assertThat(count("course_reviews", "id", review)).isZero();
        assertThat(count("course_tags", "course_id", f.courseId())).isZero();
        assertThat(tagRepository.existsById(tagId)).isTrue();
        assertThat(categoryRepository.existsById(f.categoryId())).isTrue();
        assertThat(userRepository.existsById(f.teacherId())).isTrue();
        assertThat(userRepository.existsById(student)).isTrue();
    }

    @Test
    void exposesStructuredCourseAndHidesCorrectOptionsInApi() throws Exception {
        Fixture f = fixture();
        long quiz = quizzes.create(f.moduleId(), quizInput(f)).id();
        mvc.perform(get("/api/courses/{id}", f.courseId())).andExpect(status().isOk())
                .andExpect(jsonPath("$.modules[0].lessons[0].id").value(f.lessonId()));
        mvc.perform(get("/api/quizzes/{id}", quiz)).andExpect(status().isOk())
                .andExpect(jsonPath("$.questions[0].options[0].label").value("Первый"))
                .andExpect(jsonPath("$.questions[0].options[0].correct").doesNotExist());
    }

    @Test
    void returnsRestStatusesAndProblemDetails() throws Exception {
        mvc.perform(get("/api/courses/{id}", Long.MAX_VALUE)).andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        mvc.perform(get("/api/courses/0")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"","email":"invalid","role":"STUDENT"}
                """)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.length()").value(2));
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"Новый студент","email":"api-%s@example.test","role":"STUDENT"}
                """.formatted(UUID.randomUUID())))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"));
        Fixture f = fixture();
        long student = user(Role.STUDENT);
        mvc.perform(post("/api/courses/{id}/enrollments", f.courseId()).param("studentId", "" + student))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/courses/{id}/enrollments", f.courseId()).param("studentId", "" + student))
                .andExpect(status().isConflict());
        mvc.perform(delete("/api/courses/{course}/enrollments/{student}", f.courseId(), student))
                .andExpect(status().isNoContent());
    }

    @Test
    void rejectsInvalidDatesAndDeletingReferencedClassification() {
        Fixture f = fixture();
        assertThatThrownBy(() -> content.addSession(f.courseId(),
                new SessionInput("Занятие", future(), Instant.now(), null)))
                .isInstanceOf(PlatformException.class).hasMessageContaining("позже");
        assertThatThrownBy(() -> classification.deleteCategory(f.categoryId()))
                .isInstanceOf(PlatformException.class).hasMessageContaining("используется");
    }

    private Fixture fixture() {
        long teacher = user(Role.TEACHER);
        long category = classification.addCategory("Категория " + UUID.randomUUID()).id();
        long course = courses.create(new CourseInput("Курс", "Описание", category, teacher, Set.of())).id();
        long module = content.addModule(course, new ModuleInput("Модуль", "", 1)).id();
        long lesson = content.addLesson(module, new LessonInput("Урок", "Содержание", 1)).id();
        return new Fixture(teacher, category, course, module, lesson);
    }

    private long user(Role role) {
        return accounts.create(new NewUser(role.name(), UUID.randomUUID() + "@example.test", role)).id();
    }

    private long enrollStudent(Fixture fixture) {
        long student = user(Role.STUDENT);
        enrollments.enroll(fixture.courseId(), student);
        return student;
    }

    private long assignment(Fixture fixture, Instant dueAt) {
        return assignments.create(fixture.lessonId(),
                new AssignmentInput(fixture.teacherId(), "Практика", "Выполните задание", dueAt, 10)).id();
    }

    private QuizInput quizInput(Fixture fixture) {
        return new QuizInput(fixture.teacherId(), "Тест", List.of(
                new QuestionInput("Выберите два варианта", QuestionType.MULTIPLE_CHOICE, List.of(
                        new OptionInput("Первый", true), new OptionInput("Второй", true),
                        new OptionInput("Третий", false)))));
    }

    private static Instant future() {
        return Instant.now().plus(7, ChronoUnit.DAYS);
    }

    private long count(String table, String column, long id) {
        return jdbc.queryForObject("select count(*) from " + table + " where " + column + " = ?", Long.class, id);
    }

    private record Fixture(long teacherId, long categoryId, long courseId, long moduleId, long lessonId) {
    }
}
