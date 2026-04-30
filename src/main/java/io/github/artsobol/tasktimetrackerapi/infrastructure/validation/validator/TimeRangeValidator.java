package io.github.artsobol.tasktimetrackerapi.infrastructure.validation.validator;
import io.github.artsobol.tasktimetrackerapi.infrastructure.validation.annotation.ValidTimeRange;
import io.github.artsobol.tasktimetrackerapi.infrastructure.validation.contract.TimeRangeValidation;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TimeRangeValidator
        implements ConstraintValidator<ValidTimeRange, TimeRangeValidation> {

    @Override
    public boolean isValid(
            TimeRangeValidation request,
            ConstraintValidatorContext context
    ) {
        if (request == null) {
            return true;
        }

        if (request.startTime() == null || request.endTime() == null) {
            return true;
        }

        if (!request.startTime().isBefore(request.endTime())) {

            context.disableDefaultConstraintViolation();

            context.buildConstraintViolationWithTemplate(
                            "{timerecord.endTime.afterStartTime}"
                    )
                    .addPropertyNode("endTime")
                    .addConstraintViolation();

            return false;
        }

        return true;
    }
}