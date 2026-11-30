package ru.ormcourse.academy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import ru.ormcourse.academy.entity.EnrollmentStatus;

import java.time.Instant;

public final class LearningData {
    private LearningData() {
    }

    public record StatusInput(@NotNull EnrollmentStatus status) {
    }

    public record EnrollmentView(long id, long studentId, String studentName, long courseId, String courseTitle,
                                 Instant enrolledAt, EnrollmentStatus status) {
    }

    public record AssignmentInput(@NotNull @Positive Long teacherId, @NotBlank @Size(max = 200) String title,
                                  @NotBlank @Size(max = 8000) String description, @NotNull Instant dueAt,
                                  @NotNull @Positive Integer maxScore) {
    }

    public record AssignmentView(long id, long lessonId, String title, String description, Instant dueAt,
                                 int maxScore) {
    }

    public record SubmissionInput(@NotNull @Positive Long studentId, @NotBlank @Size(max = 12000) String content) {
    }

    public record GradeInput(@NotNull @Positive Long teacherId, @NotNull @PositiveOrZero Integer score,
                             @Size(max = 4000) String feedback) {
    }

    public record SubmissionView(long id, long assignmentId, long studentId, String content, Instant submittedAt,
                                 Integer score, String feedback) {
    }
}
