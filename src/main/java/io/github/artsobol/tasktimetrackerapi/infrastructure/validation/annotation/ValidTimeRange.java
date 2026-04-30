package io.github.artsobol.tasktimetrackerapi.infrastructure.validation.annotation;

import io.github.artsobol.tasktimetrackerapi.infrastructure.validation.validator.TimeRangeValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = TimeRangeValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTimeRange {

    String message() default "{validation.time.invalid.range}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}