package org.example.dtos.validators;

import org.example.dtos.validators.annotation.ConsumptionLimit;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ConsumptionValidator implements ConstraintValidator<ConsumptionLimit, Float> {

    private float max; // limita maxima

    @Override
    public void initialize(ConsumptionLimit annotation) {
        this.max = annotation.value(); // preluam valoarea din anotare
    }

    @Override
    public boolean isValid(Float value, ConstraintValidatorContext context) {
        if (value == null) return true; // lasam @NotNull sa verifice prezenta
        return value <= max; // validam ca valoarea nu depaseste limita
    }
}
