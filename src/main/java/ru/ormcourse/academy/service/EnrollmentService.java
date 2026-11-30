package ru.ormcourse.academy.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ormcourse.academy.dto.LearningData.EnrollmentView;
import ru.ormcourse.academy.entity.Enrollment;
import ru.ormcourse.academy.entity.EnrollmentStatus;
import ru.ormcourse.academy.repository.EnrollmentRepository;

import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class EnrollmentService {
    private final EnrollmentRepository enrollments;
    private final PlatformAccess access;

    EnrollmentService(EnrollmentRepository enrollments, PlatformAccess access) {
        this.enrollments = enrollments;
        this.access = access;
    }

    @Transactional
    public EnrollmentView enroll(long courseId, long studentId) {
        var course = access.course(courseId);
        var student = access.student(studentId);
        if (enrollments.existsByCourseIdAndStudentId(courseId, studentId)) {
            throw PlatformException.conflict("Студент уже записан на курс.");
        }
        return view(enrollments.save(new Enrollment(course, student, Instant.now(), EnrollmentStatus.ACTIVE)));
    }

    @Transactional
    public EnrollmentView updateStatus(long courseId, long studentId, EnrollmentStatus status) {
        Enrollment enrollment = enrollment(courseId, studentId);
        enrollment.update(status);
        return view(enrollment);
    }

    @Transactional
    public void withdraw(long courseId, long studentId) {
        enrollments.delete(enrollment(courseId, studentId));
    }

    public EnrollmentView get(long courseId, long studentId) {
        return view(enrollment(courseId, studentId));
    }

    public List<EnrollmentView> forCourse(long courseId) {
        access.course(courseId);
        return enrollments.findAllByCourseIdOrderByIdAsc(courseId).stream().map(EnrollmentService::view).toList();
    }

    public List<EnrollmentView> forStudent(long studentId) {
        access.student(studentId);
        return enrollments.findAllByStudentIdOrderByIdAsc(studentId).stream().map(EnrollmentService::view).toList();
    }

    private Enrollment enrollment(long courseId, long studentId) {
        return enrollments.findByCourseIdAndStudentId(courseId, studentId)
                .orElseThrow(() -> PlatformException.notFound("Запись на курс для студента", studentId));
    }

    private static EnrollmentView view(Enrollment enrollment) {
        var student = enrollment.getStudent();
        var course = enrollment.getCourse();
        return new EnrollmentView(enrollment.getId(), student.getId(), student.getName(), course.getId(),
                course.getTitle(), enrollment.getEnrolledAt(), enrollment.getStatus());
    }
}
