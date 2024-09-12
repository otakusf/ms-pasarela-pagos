package ec.edu.ucuenca.mspasarelapagos.common.annotation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PositiveIntegerValidator implements ConstraintValidator<PositiveInteger, String> {
    public void initialize(PositiveInteger constraintAnnotation) {
    }

    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        try {
            int intValue = Integer.parseInt(value);
            return intValue > 0;
        } catch (NumberFormatException ex) {
            return false;
        }
    }
}
