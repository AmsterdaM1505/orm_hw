package ru.ormcourse.academy.service;

import org.junit.jupiter.api.Test;
import ru.ormcourse.academy.dto.QuizData.OptionInput;
import ru.ormcourse.academy.dto.QuizData.QuestionInput;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static ru.ormcourse.academy.entity.QuestionType.MULTIPLE_CHOICE;
import static ru.ormcourse.academy.entity.QuestionType.SINGLE_CHOICE;

class QuizRulesTest {
    private final Map<Long, QuizRules.QuestionKey> quiz = Map.of(
            1L, new QuizRules.QuestionKey(SINGLE_CHOICE, Set.of(11L, 12L), Set.of(11L)),
            2L, new QuizRules.QuestionKey(MULTIPLE_CHOICE, Set.of(21L, 22L, 23L), Set.of(21L, 22L)));

    @Test
    void awardsOnePointPerExactlyCorrectAnswer() {
        assertThat(QuizRules.score(quiz, Map.of(1L, Set.of(11L), 2L, Set.of(22L, 21L)))).isEqualTo(2);
    }

    @Test
    void partialWrongAndUnansweredQuestionsGiveZeroPoints() {
        assertThat(QuizRules.score(quiz, Map.of(2L, Set.of(21L)))).isZero();
        assertThat(QuizRules.score(quiz, Map.of(1L, Set.of(12L), 2L, Set.of(21L, 22L, 23L)))).isZero();
        assertThat(QuizRules.score(quiz, Map.of())).isZero();
    }

    @Test
    void rejectsOptionsFromOtherQuestions() {
        assertThatThrownBy(() -> QuizRules.score(quiz, Map.of(1L, Set.of(21L))))
                .isInstanceOf(PlatformException.class).hasMessageContaining("не относится");
    }

    @Test
    void rejectsUnknownQuestions() {
        assertThatThrownBy(() -> QuizRules.score(quiz, Map.of(3L, Set.of(11L))))
                .isInstanceOf(PlatformException.class).hasMessageContaining("другого теста");
    }

    @Test
    void rejectsMultipleOptionsForASingleChoiceQuestion() {
        assertThatThrownBy(() -> QuizRules.score(quiz, Map.of(1L, Set.of(11L, 12L))))
                .isInstanceOf(PlatformException.class).hasMessageContaining("один вариант");
    }

    @Test
    void validatesNumberOfCorrectOptions() {
        var correct = new OptionInput("Верно", true);
        var incorrect = new OptionInput("Неверно", false);
        QuizRules.validateDefinition(List.of(new QuestionInput("Вопрос", SINGLE_CHOICE, List.of(correct, incorrect))));
        assertThatThrownBy(() -> QuizRules.validateDefinition(List.of(
                new QuestionInput("Вопрос", SINGLE_CHOICE, List.of(correct, correct)))))
                .isInstanceOf(PlatformException.class).hasMessageContaining("ровно один");
        assertThatThrownBy(() -> QuizRules.validateDefinition(List.of(
                new QuestionInput("Вопрос", MULTIPLE_CHOICE, List.of(incorrect, incorrect)))))
                .isInstanceOf(PlatformException.class).hasMessageContaining("хотя бы один");
    }
}
