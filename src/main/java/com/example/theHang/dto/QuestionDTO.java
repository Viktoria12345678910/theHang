package com.example.theHang.dto;

import com.example.theHang.model.Question;

public record QuestionDTO(
        Long id,
        String question,
        Long formId
) {
    public static QuestionDTO fromEntity(Question question) {
        return new QuestionDTO(
                question.getId(),
                question.getQuestion(),
                question.getForm() != null ? question.getForm().getId() : null
        );
    }
}
