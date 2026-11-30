package ru.ormcourse.academy.service;

import ru.ormcourse.academy.dto.QuizData.OptionInput;
import ru.ormcourse.academy.dto.QuizData.QuestionInput;
import ru.ormcourse.academy.entity.QuestionType;

import java.util.List;
import java.util.Map;
import java.util.Set;

final class QuizRules {
    private QuizRules() {
    }

    record QuestionKey(QuestionType type, Set<Long> optionIds, Set<Long> correctIds) {
    }

    static void validateDefinition(List<QuestionInput> questions) {
        for (QuestionInput question : questions) {
            long correct = question.options().stream().filter(OptionInput::correct).count();
            if (question.type() == QuestionType.SINGLE_CHOICE && correct != 1) {
                throw PlatformException.invalid("У вопроса с одиночным выбором должен быть ровно один верный ответ.");
            }
            if (question.type() == QuestionType.MULTIPLE_CHOICE && correct == 0) {
                throw PlatformException.invalid("У вопроса с множественным выбором нужен хотя бы один верный ответ.");
            }
        }
    }

    static int score(Map<Long, QuestionKey> questions, Map<Long, Set<Long>> answers) {
        int score = 0;
        for (var entry : answers.entrySet()) {
            QuestionKey question = questions.get(entry.getKey());
            Set<Long> selected = entry.getValue();
            if (question == null) {
                throw PlatformException.invalid("В ответах указан вопрос из другого теста.");
            }
            if (!question.optionIds().containsAll(selected)) {
                throw PlatformException.invalid("Выбран вариант, который не относится к этому вопросу.");
            }
            if (question.type() == QuestionType.SINGLE_CHOICE && selected.size() > 1) {
                throw PlatformException.invalid("Для одиночного выбора разрешён только один вариант.");
            }
            if (question.correctIds().equals(selected)) {
                score++;
            }
        }
        return score;
    }
}
