package ec.edu.ucuenca.mspasarelapagos.common.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.CONSTRUCTOR;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.ElementType.TYPE_USE;

/*
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PositiveLongValidator.class)
*/
@Target({ METHOD, FIELD, ANNOTATION_TYPE, CONSTRUCTOR, PARAMETER, TYPE_USE })
//@Retention(RUNTIME)
//@Constraint(validatedBy = { })

@Documented
@Constraint(validatedBy = PositiveLongValidator.class)
/*@Target({ ElementType.METHOD, ElementType.FIELD })*/
@Retention(RetentionPolicy.CLASS)
public @interface PositiveLong {
    String message() default "THE VALUE MUST BE A POSITIVE LONG";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
