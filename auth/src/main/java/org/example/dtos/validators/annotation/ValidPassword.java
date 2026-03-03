package org.example.dtos.validators.annotation;

import org.example.dtos.validators.PasswordValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({
        ElementType.FIELD,
        ElementType.PARAMETER,
        ElementType.METHOD
})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = PasswordValidator.class)
public @interface ValidPassword {

    String message() default
            "Password must be at least 8 characters long and include an uppercase letter, a number, and a special character";

    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
