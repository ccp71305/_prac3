package com.inttra.mercury.webbl.validation;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.webbl.model.WebBL;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ValidationContextTest {

    @Test
    void testAddValidationRule() {
        ValidationContext context = new ValidationContext();
        ValidationRule rule = mock(ValidationRule.class);

        context.addValidationRule(rule);

        assertEquals(1, context.getValidationRules().size());
        assertTrue(context.getValidationRules().contains(rule));
    }

    @Test
    void testAddValidationError() {
        ValidationContext context = new ValidationContext();
        ValidationError error = mock(ValidationError.class);

        context.addValidationError(error);

        assertEquals(1, context.getValidationErrors().size());
        assertTrue(context.getValidationErrors().contains(error));
    }

    @Test
    void testAddAllValidationErrors() {
        ValidationContext context = new ValidationContext();
        ValidationError error1 = mock(ValidationError.class);
        ValidationError error2 = mock(ValidationError.class);

        context.addAllValidationError(List.of(error1, error2));

        assertEquals(2, context.getValidationErrors().size());
        assertTrue(context.getValidationErrors().containsAll(List.of(error1, error2)));
    }

    @Test
    void testHasValidationError() {
        ValidationContext context = new ValidationContext();
        ValidationError error = mock(ValidationError.class);
        when(error.getValidationType()).thenReturn("ERROR");

        context.addValidationError(error);

        assertTrue(context.hasValidationError());
    }

    @Test
    void testGetLocaleWithPreferredLanguage() {
        User user = mock(User.class);
        doReturn("US").when(user).getPreferredLanguage();
        ValidationContext context = new ValidationContext();
        WebBL webBL = mock(WebBL.class);
        context.setWebBL(webBL);

        Locale locale = context.getLocale();

        assertEquals(Locale.US, locale);
    }

    @Test
    void testGetLocaleWithDefaultLanguage() {
        InttraPrincipal actor = mock(InttraPrincipal.class);
        ValidationContext context = new ValidationContext();
        WebBL webBL = mock(WebBL.class);
        context.setWebBL(webBL);

        Locale locale = context.getLocale();

        assertEquals(Locale.getDefault(), locale);
    }

    @Test
    void testSetAndGetWebBL() {
        ValidationContext context = new ValidationContext();
        WebBL webBL = mock(WebBL.class);

        context.setWebBL(webBL);

        assertEquals(webBL, context.getWebBL());
    }
}