package ru.ormcourse.academy.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.ormcourse.academy.dto.AccountData.NewUser;
import ru.ormcourse.academy.dto.AccountData.ProfileInput;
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
import ru.ormcourse.academy.entity.QuestionType;
import ru.ormcourse.academy.entity.Role;
import ru.ormcourse.academy.repository.UserRepository;
import ru.ormcourse.academy.service.AccountService;
import ru.ormcourse.academy.service.AssignmentService;
import ru.ormcourse.academy.service.ClassificationService;
import ru.ormcourse.academy.service.ContentService;
import ru.ormcourse.academy.service.CourseService;
import ru.ormcourse.academy.service.EnrollmentService;
import ru.ormcourse.academy.service.QuizService;
import ru.ormcourse.academy.service.ReviewService;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@ConditionalOnProperty(name = "academy.demo", havingValue = "true")
class DemoData implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DemoData.class);
    private static final String TEACHER_EMAIL = "teacher@example.test";

    private final UserRepository users;
    private final AccountService accounts;
    private final ClassificationService classification;
    private final CourseService courses;
    private final ContentService content;
    private final EnrollmentService enrollment;
    private final AssignmentService assignments;
    private final QuizService quizzes;
    private final ReviewService reviews;

    DemoData(UserRepository users, AccountService accounts, ClassificationService classification, CourseService courses,
             ContentService content, EnrollmentService enrollment, AssignmentService assignments, QuizService quizzes,
             ReviewService reviews) {
        this.users = users;
        this.accounts = accounts;
        this.classification = classification;
        this.courses = courses;
        this.content = content;
        this.enrollment = enrollment;
        this.assignments = assignments;
        this.quizzes = quizzes;
        this.reviews = reviews;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.findByEmail(TEACHER_EMAIL).isPresent()) {
            return;
        }
        long teacherId = accounts.create(new NewUser("Елена Соколова", TEACHER_EMAIL, Role.TEACHER)).id();
        long studentId = accounts.create(new NewUser("Анна Волкова", "anna@example.test", Role.STUDENT)).id();
        accounts.create(new NewUser("Михаил Орлов", "mikhail@example.test", Role.STUDENT));
        accounts.updateProfile(teacherId, new ProfileInput("Веду занятия по Java и базам данных.", null));

        long courseId = createCourse(teacherId);
        enrollment.enroll(courseId, studentId);
        long moduleId = content.addModule(courseId, new ModuleInput("Первая модель данных",
                "Сущности, первичные ключи и связи", 1)).id();
        long lessonId = content.addLesson(moduleId, new LessonInput("Сущности JPA",
                "Сущность отображается на таблицу. Поле с @Id задаёт первичный ключ.", 1)).id();
        content.addMaterial(lessonId, new MaterialInput("Руководство Hibernate ORM",
                "https://docs.hibernate.org/orm/6.6/userguide/html_single/Hibernate_User_Guide.html"));
        long relationsLessonId = content.addLesson(moduleId, new LessonInput("Связи между сущностями",
                "В связи @OneToMany / @ManyToOne внешний ключ обычно хранится на стороне «многие».", 2)).id();
        addHomework(teacherId, studentId, lessonId, relationsLessonId);
        addQuiz(teacherId, studentId, moduleId);

        long loading = content.addModule(courseId, new ModuleInput("Транзакции и загрузка",
                "Границы сессии и выборка нужных данных", 2)).id();
        content.addLesson(loading, new LessonInput("Ленивая загрузка",
                "Коллекция LAZY загружается при первом обращении в открытом контексте персистентности.", 1));

        Instant startsAt = Instant.now().plus(7, ChronoUnit.DAYS);
        content.addSession(courseId, new SessionInput("Практикум по JPA", startsAt,
                startsAt.plus(90, ChronoUnit.MINUTES), null));
        reviews.create(courseId, studentId, new ReviewInput(5, "Примеры связей помогли разобраться с внешними ключами."));
        log.info("Подготовлен демонстрационный курс с ID {}", courseId);
    }

    private long createCourse(long teacherId) {
        long categoryId = classification.addCategory("Базы данных и Java").id();
        long java = classification.addTag("Java").id();
        long hibernate = classification.addTag("Hibernate").id();
        return courses.create(new CourseInput("Основы ORM и Hibernate",
                "Учебный курс по отображению Java-объектов на реляционную базу данных.",
                categoryId, teacherId, Set.of(java, hibernate))).id();
    }

    private void addHomework(long teacherId, long studentId, long lessonId, long relationsLessonId) {
        Instant dueAt = Instant.now().plus(90, ChronoUnit.DAYS);
        long assignmentId = assignments.create(lessonId, new AssignmentInput(teacherId, "Первая сущность",
                "Опишите сущность Book с идентификатором и названием. Объясните роль @Id.", dueAt, 10)).id();
        long submissionId = assignments.submit(assignmentId, new SubmissionInput(studentId,
                "Book содержит Long id с @Id и String title. @Id обозначает первичный ключ.")).id();
        assignments.grade(submissionId, new GradeInput(teacherId, 9, "Добавьте ограничение nullable для title."));
        assignments.create(relationsLessonId, new AssignmentInput(teacherId, "Автор и книги",
                "Опишите связь между автором и его книгами и укажите сторону-владельца.", dueAt, 10));
    }

    private void addQuiz(long teacherId, long studentId, long moduleId) {
        var quiz = quizzes.create(moduleId, new QuizInput(teacherId, "Модель данных JPA", List.of(
                new QuestionInput("Какая аннотация задаёт первичный ключ?", QuestionType.SINGLE_CHOICE,
                        List.of(new OptionInput("@Id", true), new OptionInput("@Table", false))),
                new QuestionInput("Какие аннотации описывают связь?", QuestionType.MULTIPLE_CHOICE,
                        List.of(new OptionInput("@OneToMany", true), new OptionInput("@ManyToOne", true),
                                new OptionInput("@Column", false))))));
        var first = quiz.questions().get(0);
        var second = quiz.questions().get(1);
        quizzes.take(quiz.id(), new AttemptInput(studentId, Map.of(
                first.id(), Set.of(first.options().get(0).id()),
                second.id(), Set.of(second.options().get(0).id(), second.options().get(1).id()))));
    }
}
