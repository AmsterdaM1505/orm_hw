package ru.ormcourse.academy.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ormcourse.academy.dto.QuizData.AttemptInput;
import ru.ormcourse.academy.dto.QuizData.AttemptView;
import ru.ormcourse.academy.dto.QuizData.OptionView;
import ru.ormcourse.academy.dto.QuizData.QuestionInput;
import ru.ormcourse.academy.dto.QuizData.QuestionView;
import ru.ormcourse.academy.dto.QuizData.QuizInput;
import ru.ormcourse.academy.dto.QuizData.QuizSummary;
import ru.ormcourse.academy.dto.QuizData.QuizView;
import ru.ormcourse.academy.entity.AnswerOption;
import ru.ormcourse.academy.entity.Question;
import ru.ormcourse.academy.entity.Quiz;
import ru.ormcourse.academy.entity.QuizSubmission;
import ru.ormcourse.academy.repository.CourseModuleRepository;
import ru.ormcourse.academy.repository.QuizRepository;
import ru.ormcourse.academy.repository.QuizSubmissionRepository;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static ru.ormcourse.academy.service.PlatformAccess.require;

@Service
@Transactional(readOnly = true)
public class QuizService {
    private final QuizRepository quizzes;
    private final QuizSubmissionRepository attempts;
    private final CourseModuleRepository modules;
    private final PlatformAccess access;

    QuizService(QuizRepository quizzes, QuizSubmissionRepository attempts, CourseModuleRepository modules,
                PlatformAccess access) {
        this.quizzes = quizzes;
        this.attempts = attempts;
        this.modules = modules;
        this.access = access;
    }

    @Transactional
    public QuizView create(long moduleId, QuizInput input) {
        var module = require(modules, moduleId, "Модуль");
        access.courseTeacher(module.getCourse(), input.teacherId());
        QuizRules.validateDefinition(input.questions());
        Quiz quiz = new Quiz(module, input.title().strip());
        addQuestions(quiz, input.questions());
        return view(quizzes.save(quiz));
    }

    public List<QuizSummary> list(long moduleId) {
        require(modules, moduleId, "Модуль");
        return quizzes.findAllByModuleIdOrderByIdAsc(moduleId).stream()
                .map(quiz -> new QuizSummary(quiz.getId(), quiz.getModule().getId(), quiz.getTitle())).toList();
    }

    public QuizView get(long id) {
        return view(require(quizzes, id, "Тест"));
    }

    @Transactional
    public QuizView update(long id, QuizInput input) {
        Quiz quiz = lockQuiz(id);
        access.courseTeacher(quiz.getModule().getCourse(), input.teacherId());
        if (attempts.existsByQuizId(id)) {
            throw PlatformException.conflict("Тест уже проходили. Для нового набора вопросов создайте новый тест.");
        }
        QuizRules.validateDefinition(input.questions());
        quiz.update(input.title().strip());
        quiz.clearQuestions();
        addQuestions(quiz, input.questions());
        quizzes.flush();
        return view(quiz);
    }

    @Transactional
    public void delete(long id, long teacherId) {
        Quiz quiz = lockQuiz(id);
        access.courseTeacher(quiz.getModule().getCourse(), teacherId);
        quizzes.delete(quiz);
    }

    @Transactional
    public AttemptView take(long id, AttemptInput input) {
        Quiz quiz = lockQuiz(id);
        var student = access.enrolledStudent(quiz.getModule().getCourse(), input.studentId());
        var keys = quiz.getQuestions().stream().collect(Collectors.toMap(Question::getId, QuizService::key));
        int score = QuizRules.score(keys, input.answers());
        return attemptView(attempts.save(new QuizSubmission(quiz, student, score, keys.size(), Instant.now())));
    }

    public AttemptView attempt(long id) {
        return attemptView(require(attempts, id, "Результат теста"));
    }

    public List<AttemptView> forQuiz(long quizId) {
        require(quizzes, quizId, "Тест");
        return attempts.findAllByQuizIdOrderByIdAsc(quizId).stream().map(QuizService::attemptView).toList();
    }

    public List<AttemptView> forStudent(long studentId) {
        access.student(studentId);
        return attempts.findAllByStudentIdOrderByIdAsc(studentId).stream().map(QuizService::attemptView).toList();
    }

    private Quiz lockQuiz(long id) {
        return quizzes.findForUpdate(id).orElseThrow(() -> PlatformException.notFound("Тест", id));
    }

    private static void addQuestions(Quiz quiz, List<QuestionInput> inputs) {
        for (QuestionInput input : inputs) {
            Question question = quiz.addQuestion(input.prompt().strip(), input.type());
            input.options().forEach(option -> question.addOption(option.label().strip(), option.correct()));
        }
    }

    private static QuizRules.QuestionKey key(Question question) {
        Set<Long> optionIds = new HashSet<>();
        Set<Long> correctIds = new HashSet<>();
        for (AnswerOption option : question.getOptions()) {
            optionIds.add(option.getId());
            if (option.isCorrect()) {
                correctIds.add(option.getId());
            }
        }
        return new QuizRules.QuestionKey(question.getType(), optionIds, correctIds);
    }

    private static QuizView view(Quiz quiz) {
        var questions = quiz.getQuestions().stream().map(question -> new QuestionView(
                question.getId(), question.getPrompt(), question.getType(),
                question.getOptions().stream().map(option -> new OptionView(option.getId(), option.getLabel()))
                        .toList())).toList();
        return new QuizView(quiz.getId(), quiz.getModule().getId(), quiz.getTitle(), questions);
    }

    private static AttemptView attemptView(QuizSubmission attempt) {
        return new AttemptView(attempt.getId(), attempt.getQuiz().getId(), attempt.getStudent().getId(),
                attempt.getScore(), attempt.getQuestionCount(), attempt.getTakenAt());
    }
}
