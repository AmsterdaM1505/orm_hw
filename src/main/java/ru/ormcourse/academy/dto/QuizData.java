package ru.ormcourse.academy.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import ru.ormcourse.academy.entity.QuestionType;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class QuizData {
    private QuizData() {
    }

    public record QuizInput(@NotNull @Positive Long teacherId, @NotBlank @Size(max = 200) String title,
                            @NotNull @Size(min = 1, max = 50) List<@NotNull @Valid QuestionInput> questions) {
    }

    public record QuestionInput(@NotBlank @Size(max = 2000) String prompt, @NotNull QuestionType type,
                                @NotNull @Size(min = 2, max = 20) List<@NotNull @Valid OptionInput> options) {
    }

    public record OptionInput(@NotBlank @Size(max = 1000) String label, @NotNull Boolean correct) {
    }

    public record QuizSummary(long id, long moduleId, String title) {
    }

    public record QuizView(long id, long moduleId, String title, List<QuestionView> questions) {
    }

    public record QuestionView(long id, String prompt, QuestionType type, List<OptionView> options) {
    }

    public record OptionView(long id, String label) {
    }

    public record AttemptInput(@NotNull @Positive Long studentId,
                               @NotNull @Size(max = 50) Map<@NotNull @Positive Long,
                                       @NotNull @Size(max = 20) Set<@NotNull @Positive Long>> answers) {
    }

    public record AttemptView(long id, long quizId, long studentId, int score, int questionCount, Instant takenAt) {
    }
}
