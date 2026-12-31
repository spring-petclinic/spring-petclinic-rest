package org.springframework.validation;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.samples.petclinic.rest.validation.PetAgeValidator;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PetAgeValidatorTest {

    private final PetAgeValidator validator = new PetAgeValidator();

    @Test
    void shouldReturnFalseWhenBirthDateIsInFuture() {
        LocalDate futureDate = LocalDate.now().plusDays(1);

        ConstraintValidatorContext context = mock(ConstraintValidatorContext.class);
        when(context.buildConstraintViolationWithTemplate(anyString()))
                .thenReturn(mock(ConstraintValidatorContext.ConstraintViolationBuilder.class));

        boolean result = validator.isValid(futureDate, context);

        assertFalse(result);
    }

    @Test
    void shouldReturnFalseWhenBirthDateIsOlderThan50Years() {
        LocalDate tooOldDate = LocalDate.now().minusYears(51);

        ConstraintValidatorContext context = mock(ConstraintValidatorContext.class);
        when(context.buildConstraintViolationWithTemplate(anyString()))
                .thenReturn(mock(ConstraintValidatorContext.ConstraintViolationBuilder.class));

        boolean result = validator.isValid(tooOldDate, context);

        assertFalse(result);
    }

    @Test
    void shouldReturnTrueWhenBirthDateIsValid() {
        LocalDate validDate = LocalDate.now().minusYears(10);

        boolean result = validator.isValid(validDate, null);

        assertTrue(result);
    }

    @Test
    void shouldReturnTrueWhenBirthDateIsNull() {
        boolean result = validator.isValid(null, null);

        assertTrue(result);
    }

    @Test
    void shouldReturnTrueWhenBirthDateIsToday() {
        assertTrue(validator.isValid(LocalDate.now(), null));
    }

    @Test
    void shouldReturnTrueWhenBirthDateIsExactly50YearsAgo() {
        assertTrue(validator.isValid(LocalDate.now().minusYears(50), null));
    }

    @Test
    void shouldReturnFalseWhenBirthDateIsOneDayOlderThan50Years() {
        ConstraintValidatorContext context = mockContext();

        assertFalse(validator.isValid(LocalDate.now().minusYears(50).minusDays(1), context));
    }

    @Test
    void shouldReportFutureDateMessage() {
        ConstraintValidatorContext context = mockContext();

        validator.isValid(LocalDate.now().plusDays(1), context);

        verify(context).disableDefaultConstraintViolation();
        verify(context).buildConstraintViolationWithTemplate("Birth date cannot be in the future");
        verify(context, never()).buildConstraintViolationWithTemplate("Birth date cannot be older than 50 years");
    }

    @Test
    void shouldReportTooOldMessage() {
        ConstraintValidatorContext.ConstraintViolationBuilder builder =
                mock(ConstraintValidatorContext.ConstraintViolationBuilder.class);
        ConstraintValidatorContext context = mock(ConstraintValidatorContext.class);
        when(context.buildConstraintViolationWithTemplate(anyString())).thenReturn(builder);

        validator.isValid(LocalDate.now().minusYears(60), context);

        verify(context).disableDefaultConstraintViolation();
        verify(context).buildConstraintViolationWithTemplate("Birth date cannot be older than 50 years");
        verify(builder).addConstraintViolation();
    }

    @Test
    void shouldNotTouchContextWhenBirthDateIsValid() {
        ConstraintValidatorContext context = mock(ConstraintValidatorContext.class);

        assertTrue(validator.isValid(LocalDate.now().minusYears(5), context));

        verifyNoInteractions(context);
    }

    private ConstraintValidatorContext mockContext() {
        ConstraintValidatorContext context = mock(ConstraintValidatorContext.class);
        when(context.buildConstraintViolationWithTemplate(anyString()))
                .thenReturn(mock(ConstraintValidatorContext.ConstraintViolationBuilder.class));
        return context;
    }
}