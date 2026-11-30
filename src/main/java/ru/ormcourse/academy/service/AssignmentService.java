package ru.ormcourse.academy.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ormcourse.academy.dto.LearningData.AssignmentInput;
import ru.ormcourse.academy.dto.LearningData.AssignmentView;
import ru.ormcourse.academy.dto.LearningData.GradeInput;
import ru.ormcourse.academy.dto.LearningData.SubmissionInput;
import ru.ormcourse.academy.dto.LearningData.SubmissionView;
import ru.ormcourse.academy.entity.Assignment;
import ru.ormcourse.academy.entity.Course;
import ru.ormcourse.academy.entity.Submission;
import ru.ormcourse.academy.repository.AssignmentRepository;
import ru.ormcourse.academy.repository.LessonRepository;
import ru.ormcourse.academy.repository.SubmissionRepository;

import java.time.Instant;
import java.util.List;

import static ru.ormcourse.academy.service.PlatformAccess.require;

@Service
@Transactional(readOnly = true)
public class AssignmentService {
    private final AssignmentRepository assignments;
    private final LessonRepository lessons;
    private final SubmissionRepository submissions;
    private final PlatformAccess access;

    AssignmentService(AssignmentRepository assignments, LessonRepository lessons,
                      SubmissionRepository submissions, PlatformAccess access) {
        this.assignments = assignments;
        this.lessons = lessons;
        this.submissions = submissions;
        this.access = access;
    }

    @Transactional
    public AssignmentView create(long lessonId, AssignmentInput input) {
        var lesson = require(lessons, lessonId, "Урок");
        access.courseTeacher(lesson.getModule().getCourse(), input.teacherId());
        return view(assignments.save(new Assignment(lesson, input.title().strip(), input.description(),
                input.dueAt(), input.maxScore())));
    }

    public List<AssignmentView> forLesson(long lessonId) {
        require(lessons, lessonId, "Урок");
        return assignments.findAllByLessonIdOrderByIdAsc(lessonId).stream().map(AssignmentService::view).toList();
    }

    public AssignmentView get(long id) {
        return view(require(assignments, id, "Задание"));
    }

    @Transactional
    public AssignmentView update(long id, AssignmentInput input) {
        Assignment assignment = lockAssignment(id);
        access.courseTeacher(courseOf(assignment), input.teacherId());
        if (submissions.existsByAssignmentIdAndScoreGreaterThan(id, input.maxScore())) {
            throw PlatformException.conflict("Новый максимум ниже уже выставленной оценки.");
        }
        assignment.update(input.title().strip(), input.description(), input.dueAt(), input.maxScore());
        return view(assignment);
    }

    @Transactional
    public void delete(long id, long teacherId) {
        Assignment assignment = lockAssignment(id);
        access.courseTeacher(courseOf(assignment), teacherId);
        assignments.delete(assignment);
    }

    @Transactional
    public SubmissionView submit(long assignmentId, SubmissionInput input) {
        Assignment assignment = lockAssignment(assignmentId);
        var student = access.enrolledStudent(courseOf(assignment), input.studentId());
        if (submissions.existsByAssignmentIdAndStudentId(assignmentId, input.studentId())) {
            throw PlatformException.conflict("Студент уже сдал это задание.");
        }
        Instant now = Instant.now();
        if (now.isAfter(assignment.getDueAt())) {
            throw PlatformException.conflict("Срок сдачи задания истёк.");
        }
        return submissionView(submissions.save(new Submission(assignment, student, input.content(), now)));
    }

    @Transactional
    public SubmissionView grade(long submissionId, GradeInput input) {
        Submission submission = require(submissions, submissionId, "Решение");
        Assignment assignment = lockAssignment(submission.getAssignment().getId());
        access.courseTeacher(courseOf(assignment), input.teacherId());
        if (input.score() < 0 || input.score() > assignment.getMaxScore()) {
            throw PlatformException.invalid("Оценка должна быть от 0 до " + assignment.getMaxScore() + ".");
        }
        submission.update(input.score(), input.feedback());
        return submissionView(submission);
    }

    public SubmissionView submission(long id) {
        return submissionView(require(submissions, id, "Решение"));
    }

    public List<SubmissionView> submissions(long assignmentId) {
        require(assignments, assignmentId, "Задание");
        return submissions.findAllByAssignmentIdOrderByIdAsc(assignmentId).stream()
                .map(AssignmentService::submissionView).toList();
    }

    public List<SubmissionView> studentSubmissions(long studentId) {
        access.student(studentId);
        return submissions.findAllByStudentIdOrderByIdAsc(studentId).stream()
                .map(AssignmentService::submissionView).toList();
    }

    public List<AssignmentView> studentAssignments(long studentId) {
        access.student(studentId);
        return assignments.findAvailableToStudent(studentId).stream().map(AssignmentService::view).toList();
    }

    private Assignment lockAssignment(long id) {
        return assignments.findForUpdate(id).orElseThrow(() -> PlatformException.notFound("Задание", id));
    }

    private static Course courseOf(Assignment assignment) {
        return assignment.getLesson().getModule().getCourse();
    }

    private static AssignmentView view(Assignment assignment) {
        return new AssignmentView(assignment.getId(), assignment.getLesson().getId(), assignment.getTitle(),
                assignment.getDescription(), assignment.getDueAt(), assignment.getMaxScore());
    }

    private static SubmissionView submissionView(Submission submission) {
        return new SubmissionView(submission.getId(), submission.getAssignment().getId(),
                submission.getStudent().getId(), submission.getContent(), submission.getSubmittedAt(),
                submission.getScore(), submission.getFeedback());
    }
}
