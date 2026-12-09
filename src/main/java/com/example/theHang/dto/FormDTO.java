package com.example.theHang.dto;

import com.example.theHang.model.Form;


public record FormDTO(
        Long id,
        Long creatorId,
        Long answererId
) {
    public static FormDTO fromEntity(Form form) {
        return new FormDTO(
                form.getId(),
                form.getCreator() != null 
                ? form.getCreator().getId() 
                : null,
                form.getAnswerer() != null 
                ? form.getAnswerer().getId()  
                : null
        );
    }
}
