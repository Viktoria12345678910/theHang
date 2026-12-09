package com.example.theHang.dto;

import com.example.theHang.model.Answer;

public record AnswerDTO(
        Long id,
        String answer,
        Long questionId
) {
    public static AnswerDTO fromEntity(Answer answer) {
        return new AnswerDTO(
                answer.getId(),
                answer.getAnswer(),
                answer.getQuestion() != null ? answer.getQuestion().getId() : null
        );
    }
}
