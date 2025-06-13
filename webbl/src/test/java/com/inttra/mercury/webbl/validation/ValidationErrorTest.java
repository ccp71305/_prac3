package com.inttra.mercury.webbl.validation;

import com.inttra.mercury.webbl.util.MessageSupport;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.metadata.ConstraintDescriptor;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;

import java.lang.annotation.Annotation;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

class ValidationErrorTest {

    private MessageSupport messages;

    @BeforeEach
    void setUp() {
        messages = Mockito.mock(MessageSupport.class);
    }

    @Test
    void builder_withConstraintViolation_setsFieldsCorrectly() {
        ConstraintViolation<?> cv = mockConstraintViolation("javax.validation.constraints.Size", "{javax.validation.constraints.Size.message}");

        ValidationError.ValidationErrorBuilder builder = ValidationError.builder(messages, cv);
        ValidationError error = builder.build();

        assertThat(error.getCode()).isEqualTo("999990");
        assertThat(error.getConstraintViolation()).isSameAs(cv);
    }

    @Test
    void builder_withCode_setsKeyAndCode() {
        ValidationError error = ValidationError.builder(messages, "SOME_CODE").build();
        assertThat(error.getKey()).isEqualTo("SOME_CODE");
        assertThat(error.getCode()).isEqualTo("SOME_CODE");
    }

    @Test
    void builder_noArgs_buildsWithDefaults() {
        ValidationError error = ValidationError.builder().messages(messages).key("k").code("c").build();
        assertThat(error.getKey()).isEqualTo("k");
        assertThat(error.getCode()).isEqualTo("c");
        assertThat(error.getValidationType()).isEqualTo(ValidationType.ERROR.getValidationType());
    }

    @Test
    void calcCodeForKey_returnsExpectedCodes() {
        assertThat(callCalcCodeForKey("{javax.validation.constraints.Size.message}")).isEqualTo("999990");
        assertThat(callCalcCodeForKey("{javax.validation.constraints.Min.message}")).isEqualTo("999990");
        assertThat(callCalcCodeForKey("{javax.validation.constraints.Max.message}")).isEqualTo("777770");
        assertThat(callCalcCodeForKey("com.inttra.mercury.booking.util.StringListPattern")).isEqualTo("999990");
        assertThat(callCalcCodeForKey("other.key")).isEqualTo("other.key");
    }

    @Test
    void validationErrorsToResponse_mapsErrorsCorrectly() {
        ValidationError error1 = ValidationError.builder(messages, "CODE1").build();
        error1.setMessage("msg1");
        ValidationError error2 = ValidationError.builder(messages, "CODE2").build();
        error2.setMessage("msg2");

        List<ValidationError> errors = Arrays.asList(error1, error2);
        MultivaluedHashMap<String, ValidationMessage> map = ValidationError.validationErrorsToResponse(errors);

        assertThat(map.get("CODE1")).hasSize(1);
        assertThat(map.get("CODE1").get(0).getMessage()).isEqualTo("msg1");
        assertThat(map.get("CODE2")).hasSize(1);
        assertThat(map.get("CODE2").get(0).getMessage()).isEqualTo("msg2");
    }

    @Test
    void extractErrorsOrWarnings_filtersByValidationType() {
        ValidationMessage errorMsg = ValidationMessage.builder().message("err").messageType(ValidationType.ERROR.getValidationType()).build();
        ValidationMessage warnMsg = ValidationMessage.builder().message("warn").messageType(ValidationType.WARNING.getValidationType()).build();
        ValidationMessage nullTypeMsg = ValidationMessage.builder().message("nullType").messageType(null).build();

        MultivaluedHashMap<String, ValidationMessage> map = new MultivaluedHashMap<>();
        map.addAll("code", Arrays.asList(errorMsg, warnMsg, nullTypeMsg));

        MultivaluedHashMap<String, String> errors = ValidationError.extractErrorsOrWarnings(map, ValidationType.ERROR);
        assertThat(errors.get("code")).containsExactlyInAnyOrder("err", "nullType");

        MultivaluedHashMap<String, String> warnings = ValidationError.extractErrorsOrWarnings(map, ValidationType.WARNING);
        assertThat(warnings.get("code")).containsExactly("warn");
    }

    @Test
    void extractErrorsOrWarnings_handlesNullOrEmptyInput() {
        assertThat(ValidationError.extractErrorsOrWarnings(null, ValidationType.ERROR)).isEmpty();
        assertThat(ValidationError.extractErrorsOrWarnings(new MultivaluedHashMap<>(), ValidationType.ERROR)).isEmpty();
    }

    @Test
    void calcDefaultMessage_callsMessageSupport() {
        ValidationError error = ValidationError.builder(messages, "CODE").build();
        error.setMessage("Some message");
        Mockito.when(messages.resolveMessage(Mockito.any(), Mockito.any())).thenReturn("resolved");

        String result = error.calcDefaultMessage();
        assertThat(result).isEqualTo("resolved");
        Mockito.verify(messages).resolveMessage(Mockito.eq("CODE"), Mockito.any());
    }

    @Test
    void setMessage_setsMessage() {
        ValidationError error = ValidationError.builder(messages, "CODE").build();
        error.setMessage("abc");
        assertThat(error.getMessage()).isEqualTo("abc");
    }

    // --- Helpers ---

    private ConstraintViolation<?> mockConstraintViolation(String annotationClassName, String messageTemplate) {
        ConstraintViolation<?> cv = Mockito.mock(ConstraintViolation.class);
        ConstraintDescriptor<?> desc = Mockito.mock(ConstraintDescriptor.class);

        // Define a real annotation class dynamically
        class DummyAnnotation implements Annotation {
            @Override
            public Class<? extends Annotation> annotationType() {
                try {
                    return (Class<? extends Annotation>) Class.forName(annotationClassName);
                } catch (ClassNotFoundException e) {
                    return DummyAnnotation.class;
                }
            }
        }
        Annotation annotation = new DummyAnnotation();

        doReturn(desc).when(cv).getConstraintDescriptor();
        doReturn(annotation).when(desc).getAnnotation();
        doReturn(messageTemplate).when(desc).getMessageTemplate();
        return cv;
    }

    private String callCalcCodeForKey(String key) {
        try {
            java.lang.reflect.Method m = ValidationError.class.getDeclaredMethod("calcCodeForKey", String.class);
            m.setAccessible(true);
            return (String) m.invoke(null, key);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}