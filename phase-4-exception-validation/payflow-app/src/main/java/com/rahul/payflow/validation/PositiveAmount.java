package com.rahul.payflow.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)                               // where we can write it: on a field
@Retention(RetentionPolicy.RUNTIME)                      // keep it while the app runs, so it can be read
@Constraint(validatedBy = PositiveAmountValidator.class) // who does the check
public @interface PositiveAmount {

    String message() default "Amount must be more than zero, with at most 2 decimals";

    // Bean Validation needs these two lines. We do not use them.
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}