package com.example.theHang.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = HexColourValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidHexColour {
    String message() default "Color must be a valid hex code (e.g., #FF5733)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
