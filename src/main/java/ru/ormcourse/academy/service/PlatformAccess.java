package ru.ormcourse.academy.service;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;
import ru.ormcourse.academy.entity.Course;
import ru.ormcourse.academy.entity.Role;
import ru.ormcourse.academy.entity.User;
import ru.ormcourse.academy.repository.CourseRepository;
import ru.ormcourse.academy.repository.EnrollmentRepository;
import ru.ormcourse.academy.repository.UserRepository;

@Component
class PlatformAccess {
    private final UserRepository users;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;

    PlatformAccess(UserRepository users, CourseRepository courses, EnrollmentRepository enrollments) {
        this.users = users;
        this.courses = courses;
        this.enrollments = enrollments;
    }

    static <T> T require(JpaRepository<T, Long> repository, long id, String resource) {
        return repository.findById(id).orElseThrow(() -> PlatformException.notFound(resource, id));
    }

    User user(long id) {
        return require(users, id, "Пользователь");
    }

    Course course(long id) {
        return require(courses, id, "Курс");
    }

    User student(long id) {
        return requireRole(id, Role.STUDENT, "Для этой операции нужен пользователь с ролью STUDENT.");
    }

    User teacher(long id) {
        return requireRole(id, Role.TEACHER, "Для этой операции нужен пользователь с ролью TEACHER.");
    }

    private User requireRole(long id, Role role, String message) {
        User user = user(id);
        if (user.getRole() != role) {
            throw PlatformException.forbidden(message);
        }
        return user;
    }

    User enrolledStudent(Course course, long id) {
        User student = student(id);
        if (!enrollments.existsByCourseIdAndStudentId(course.getId(), id)) {
            throw PlatformException.forbidden("Студент должен быть записан на курс.");
        }
        return student;
    }

    void courseTeacher(Course course, long id) {
        User teacher = teacher(id);
        if (!course.getTeacher().getId().equals(teacher.getId())) {
            throw PlatformException.forbidden("Операция доступна преподавателю этого курса.");
        }
    }
}
