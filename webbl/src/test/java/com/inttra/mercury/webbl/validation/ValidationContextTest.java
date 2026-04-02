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
        setActor(context, user);

        Locale locale = context.getLocale();

        assertEquals(new Locale.Builder().setLanguage("US").build(), locale);
    }

    @Test
    void testGetLocaleWithDefaultLanguage() {
        InttraPrincipal actor = mock(InttraPrincipal.class);
        ValidationContext context = new ValidationContext();
        WebBL webBL = mock(WebBL.class);
        context.setWebBL(webBL);
        setActor(context, actor);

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

    @Test
    void testGetLocale_AllBranches() {
        ValidationContext context = new ValidationContext();

        // Case 1: actor is a User with blank preferred language
        User userBlank = mock(User.class);
        when(userBlank.getPreferredLanguage()).thenReturn("");
        setActor(context, userBlank);
        assertEquals(Locale.getDefault(), context.getLocale());

        // Case 2: actor is a User with language only
        User userLang = mock(User.class);
        when(userLang.getPreferredLanguage()).thenReturn("fr");
        setActor(context, userLang);
        assertEquals(new Locale.Builder().setLanguage("fr").build(), context.getLocale());

        // Case 3: actor is a User with language and country
        User userLangCountry = mock(User.class);
        when(userLangCountry.getPreferredLanguage()).thenReturn("fr_FR");
        setActor(context, userLangCountry);
        assertEquals(new Locale.Builder().setLanguage("fr").setRegion("FR").build(), context.getLocale());

        // Case 4: actor is not a User
        InttraPrincipal principal = mock(InttraPrincipal.class);
        setActor(context, principal);
        assertEquals(Locale.getDefault(), context.getLocale());
    }

    // Helper to set private actor field via reflection
    private void setActor(ValidationContext context, InttraPrincipal actor) {
        try {
            java.lang.reflect.Field field = ValidationContext.class.getDeclaredField("actor");
            field.setAccessible(true);
            field.set(context, actor);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}