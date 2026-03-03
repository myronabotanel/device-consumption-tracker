package org.example.dtos.validators.annotation;

import org.example.dtos.validators.ConsumptionValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({
        ElementType.FIELD,
        ElementType.METHOD,
        ElementType.PARAMETER,
        ElementType.ANNOTATION_TYPE,
        ElementType.TYPE_USE,
        ElementType.RECORD_COMPONENT
})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = ConsumptionValidator.class) // legatura cu validatorul
public @interface ConsumptionLimit {

    float value() default 1000f; // limita maxima implicita

    String message() default "consumption must be less than or equal to {value}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
