package com.street.pong;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import java.util.Set;

public abstract class SuperRecordValidator {

    private ValidatorFactory factory;
    protected Validator validator;

    @BeforeClass
    public void setupValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterClass
    public void teardownValidator() {
        factory.close();
    }

    protected <T> boolean temViolacao(Set<ConstraintViolation<T>> violations, String campo, String mensagem) {
        return violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals(campo)
                        && v.getMessage().equals(mensagem));
    }
}
