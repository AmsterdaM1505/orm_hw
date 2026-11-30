package ru.ormcourse.academy.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.Set;

public final class CatalogData {
    private CatalogData() {
    }

    public record CategoryInput(@NotBlank @Size(max = 120) String name) {
    }

    public record TagInput(@NotBlank @Size(max = 80) String name) {
    }

    public record Named(long id, String name) {
    }

    public record CourseInput(@NotBlank @Size(max = 200) String title, @NotNull @Size(max = 8000) String description,
                              @NotNull @Positive Long categoryId, @NotNull @Positive Long teacherId,
                              @Size(max = 50) Set<@NotNull @Positive Long> tagIds) {
    }

    public record CourseView(long id, String title, String description, Named category, Named teacher,
                             List<Named> tags) {
    }

    public record CourseDetails(CourseView course, List<ModuleDetails> modules) {
    }

    public record ModuleInput(@NotBlank @Size(max = 200) String title, @NotNull @Size(max = 8000) String description,
                              @NotNull @PositiveOrZero Integer position) {
    }

    public record ModuleView(long id, long courseId, String title, String description, int position) {
    }

    public record ModuleDetails(ModuleView module, List<LessonView> lessons) {
    }

    public record LessonInput(@NotBlank @Size(max = 200) String title, @NotNull @Size(max = 12000) String content,
                              @NotNull @PositiveOrZero Integer position) {
    }

    public record LessonView(long id, long moduleId, String title, String content, int position) {
    }

    public record MaterialInput(@NotBlank @Size(max = 200) String title,
                                @NotBlank @Size(max = 2048) @Pattern(regexp = "https?://[^\\s]+") String url) {
    }

    public record MaterialView(long id, long lessonId, String title, String url) {
    }

    public record SessionInput(@NotBlank @Size(max = 200) String title, @NotNull Instant startsAt,
                               @NotNull Instant endsAt,
                               @Size(max = 2048) @Pattern(regexp = "https?://[^\\s]+") String meetingUrl) {
    }

    public record SessionView(long id, long courseId, String title, Instant startsAt, Instant endsAt,
                              String meetingUrl) {
    }

    public record ReviewInput(@NotNull @Min(1) @Max(5) Integer rating, @NotBlank @Size(max = 4000) String comment) {
    }

    public record ReviewView(long id, long courseId, long studentId, int rating, String comment, Instant createdAt) {
    }
}
