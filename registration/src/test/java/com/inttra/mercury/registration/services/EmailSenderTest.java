package com.inttra.mercury.registration.services;

import com.inttra.mercury.cloudsdk.email.model.EmailSendResult;
import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.legacy.api.EmailResultCollector;
import com.inttra.mercury.registration.config.EnvironmentConfig;
import com.inttra.mercury.registration.config.RegistrationConfig;
import com.inttra.mercury.registration.config.RegistrationEmailConfig;
import com.inttra.mercury.registration.model.EmailType;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.networkservices.uiconfiguration.UIConfigurationService;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.util.ResourceHelper;
import static org.assertj.core.api.Assertions.*;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class EmailSenderTest {

  private EmailService emailService;
  private EmailSender emailSender;
  private final static String fromEmailAddress = "no-reply@registration-mock.inttra.com";
  private UIConfigurationService uiConfigurationService;

  @Before
  public void setUp() throws Exception {
    emailService = mock(EmailService.class);
    RegistrationEmailConfig emailSenderConfig = new RegistrationEmailConfig();
    emailSenderConfig.setSourceEmail(fromEmailAddress);
    RegistrationConfig registrationConfig = RegistrationConfig.builder()
      .emailSenderConfig(emailSenderConfig)
      .environmentConfig(EnvironmentConfig.builder()
        .shipmentPortalURL("https://ship.inttra.e2open.com")
        .myAdminHarmonizedPortalURL("https://my-admin.inttra.e2open.com")
        .build())
      .build();

    uiConfigurationService = mock(UIConfigurationService.class);
    when(uiConfigurationService.getCarrierConnectionsV2Configuration()).thenReturn(false);
  emailSender = new EmailSender(emailService, registrationConfig, uiConfigurationService);
  }

  @Test
  public void sendWelcomeEmail() throws IOException {
    // send welcome email
    RegistrationDetail submittedRegistration = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/submitted.json"), RegistrationDetail.class);
    validateEmail(submittedRegistration, EmailType.WLC, "welcomeemail.html");
  }

  @Test
  public void sendOnHoldEmail() throws IOException {
    // send welcome email
    RegistrationDetail submittedRegistration = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/submitted.json"), RegistrationDetail.class);
    validateEmail(submittedRegistration, EmailType.ONH, "onholdemail.html");
  }

  @Test
  public void sendOnApprovedEmail() throws IOException {
    // send welcome email
    RegistrationDetail submittedRegistration = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/completed.json"), RegistrationDetail.class);
    validateEmail(submittedRegistration, EmailType.APR, "approved.html");
  }

  @Test
  public void sendOnApprovedEmailV2() throws IOException {
    // send welcome email
    when(uiConfigurationService.getCarrierConnectionsV2Configuration()).thenReturn(true);
    RegistrationDetail submittedRegistration = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/completed.json"), RegistrationDetail.class);
    validateEmail(submittedRegistration, EmailType.APR, "approvedv2.html");
  }

  @Test
  public void sendOnDeclinedEmail_DNR() throws IOException {
    // send welcome email
    RegistrationDetail submittedRegistration = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/ofac_failed.json"), RegistrationDetail.class);
    validateEmail(submittedRegistration, EmailType.DNR, "declined_DNR.html");
  }

  @Test
  public void sendOnDeclinedEmail_DDA() throws IOException {
    // send welcome email
    RegistrationDetail submittedRegistration = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/ofac_failed.json"), RegistrationDetail.class);
    validateEmail(submittedRegistration, EmailType.DDA, "declined_DDA.html");
  }

  @Test
  public void sendOnDeclinedEmail_DUA() throws IOException {
    // send welcome email
    RegistrationDetail submittedRegistration = JsonSupport.fromJson(ResourceHelper.getResourceAsString("registrationdetails/ofac_failed.json"), RegistrationDetail.class);
    validateEmail(submittedRegistration, EmailType.DUA, "declined_DUA.html");
  }

  private void validateEmail(RegistrationDetail registrationDetail, EmailType emailType, String expectedEmailResource) throws IOException {
    String expectedEmailHtmlString = ResourceHelper.getResourceAsString(String.format("emails/%s/%s", registrationDetail.getPreferredLanguage(), expectedEmailResource));
    expectedEmailHtmlString = expectedEmailHtmlString.replaceAll("\\r", "").replaceAll("\\n", "").replaceAll("    ", "");

  ArgumentCaptor<String> templateNameCaptor = ArgumentCaptor.forClass(String.class);
  @SuppressWarnings("unchecked")
  ArgumentCaptor<List<String>> recipientsCaptor = ArgumentCaptor.forClass((Class)List.class);
    ArgumentCaptor<Map> variablesCaptor = ArgumentCaptor.forClass(Map.class);
    EmailResultCollector<EmailSendResult> mockResultCollector = mock(EmailResultCollector.class);
    when(emailService.sendTemplateEmail(any(), any(), any())).thenReturn(mockResultCollector);

    emailSender.sendEmail(registrationDetail, emailType);
    verify(emailService, times(1)).sendTemplateEmail(templateNameCaptor.capture(), recipientsCaptor.capture(), variablesCaptor.capture());

    assertThat(templateNameCaptor.getValue()).isEqualTo(emailType.getTemplateName());
  List<String> recipients = recipientsCaptor.getValue();
  assertThat(recipients).contains(registrationDetail.getBusinessEmail());
    Map<?,?> emailVariables = variablesCaptor.getValue();
    assertThat(emailVariables.get("sourceEmail")).isEqualTo(fromEmailAddress);
    if (emailVariables.containsKey("contentHtml")) {
      String actualHtml = String.valueOf(emailVariables.get("contentHtml")).replaceAll("\\r", "").replaceAll("\\n", "").replaceAll("    ", "");
      assertThat(actualHtml).isEqualTo(expectedEmailHtmlString);
    }
  }
}
