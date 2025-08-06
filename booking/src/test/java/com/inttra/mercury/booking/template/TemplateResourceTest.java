package com.inttra.mercury.booking.template;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.template.model.Template;
import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.booking.template.service.TemplateService;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TemplateResourceTest {

    private TemplateService templateService;
    private TemplateResource templateResource;
    private SecurityContext securityContext;
    private User user;

    @BeforeEach
    void setUp() {
        templateService = mock(TemplateService.class);
        templateResource = new TemplateResource(templateService);
        securityContext = mock(SecurityContext.class);
        user = mock(User.class);
        when(securityContext.getUserPrincipal()).thenReturn(user);
    }

    @Test
    void listTemplates_returnsTemplateSummaries() {
        TemplateSummary summary = new TemplateSummary();
        when(templateService.listTemplates(user)).thenReturn(Collections.singletonList(summary));

        List<TemplateSummary> result = templateResource.listTemplates(securityContext);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(summary, result.get(0));
        verify(templateService).listTemplates(user);
    }

    @Test
    void getTemplate_returnsTemplate() {
        Template template = new Template();
        when(templateService.getTemplate(user, "templateName")).thenReturn(template);

        Template result = templateResource.getTemplate(securityContext, "templateName");

        assertNotNull(result);
        assertEquals(template, result);
        verify(templateService).getTemplate(user, "templateName");
    }

    @Test
    void saveTemplate_returnsTemplateSummary() {
        SaveTemplateRequest request = mock(SaveTemplateRequest.class);
        TemplateSummary summary = new TemplateSummary();
        when(request.getData()).thenReturn("data");
        when(request.getCarrierId()).thenReturn(12345);
        when(request.getPortOfDischargeLocationCode()).thenReturn("portCode");
        when(request.getFormatVersion()).thenReturn("v1");
        when(templateService.saveTemplate(user, "templateName", "data", 12345, "portCode", "v1"))
                .thenReturn(summary);

        TemplateSummary result = templateResource.saveTemplate(securityContext, "templateName", request);

        assertNotNull(result);
        assertEquals(summary, result);
        verify(templateService).saveTemplate(user, "templateName", "data", 12345, "portCode", "v1");
    }

    @Test
    void deleteTemplate_executesSuccessfully() throws DBRecordNotFoundException {
        doNothing().when(templateService).deleteTemplate(user, "templateName");

        assertDoesNotThrow(() -> templateResource.deleteTemplate(securityContext, "templateName"));

        verify(templateService).deleteTemplate(user, "templateName");
    }

    @Test
    void deleteTemplate_throwsDBRecordNotFoundException() throws DBRecordNotFoundException {
        doThrow(new DBRecordNotFoundException("Not found"))
                .when(templateService).deleteTemplate(user, "templateName");

        assertThrows(DBRecordNotFoundException.class, () ->
                templateResource.deleteTemplate(securityContext, "templateName"));

        verify(templateService).deleteTemplate(user, "templateName");
    }
}