package ec.edu.ucuenca.mspasarelapagos.common.annotation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PositiveLongValidator implements ConstraintValidator<PositiveLong, Object> {
    @Override
    public void initialize(PositiveLong constraintAnnotation) {
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
       try {
           if (value instanceof Long) {
               try {
                   String stringValue = String.valueOf(value);
                   if (stringValue.contains(".")) {
                       return false;
                   }
                   long longValue = Long.parseLong(stringValue);
                   return longValue > 0;
               } catch (NumberFormatException e) {
                   return false;
               }
           }
           return false;
        } catch (NumberFormatException ex) {
            return false;
        }
    }
}
