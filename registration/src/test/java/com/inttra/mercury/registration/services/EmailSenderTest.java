package com.inttra.mercury.registration.services;

import com.google.common.base.Strings;
import com.inttra.mercury.email.model.EmailContent;
import com.inttra.mercury.email.model.EmailSendResult;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailTemplatesLoader;
import com.inttra.mercury.email.service.HandlebarsTemplateEmailSender;
import com.inttra.mercury.email.service.RawEmailSender;
import com.inttra.mercury.registration.config.EnvironmentConfig;
import com.inttra.mercury.registration.config.RegistrationConfig;
import com.inttra.mercury.registration.model.EmailType;
import com.inttra.mercury.registration.model.RegistrationDetail;
import com.inttra.mercury.registration.networkservices.uiconfiguration.UIConfigurationService;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.util.ResourceHelper;
import org.bitbucket.cowwoc.diffmatchpatch.DiffMatchPatch;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class EmailSenderTest {

  private HandlebarsTemplateEmailSender handlebarsTemplateEmailSender;
  private EmailSender emailSender;
  private RawEmailSender rawEmailSender;
  private final static String fromEmailAddress = "no-reply@registration-mock.inttra.com";
  private final List<String> emailTemplateList = Arrays.asList("WelcomeEmailTemplate.json",
          "OnHoldEmailTemplate.json",
          "ApprovedEmailTemplate.json",
          "Declined_Duplicate_AccountEmailTemplate.json",
          "Declined_No_ResponseEmailTemplate.json",
          "Declined_UserAddedEmailTemplate.json");

  private DiffMatchPatch diffMatchPatch;
  private UIConfigurationService uiConfigurationService;

  @Before
  public void setUp() throws Exception {
    rawEmailSender = mock(RawEmailSender.class);
    when(rawEmailSender.sendEmail(any(EmailContent.class), any(HashMap.class))).thenReturn(EmailSendResult.builder().messageId(UUID.randomUUID().toString()).build());
    EmailTemplatesLoader emailTemplatesLoader = new EmailTemplatesLoader(emailTemplateList);

    handlebarsTemplateEmailSender = new HandlebarsTemplateEmailSender(null, rawEmailSender, emailTemplatesLoader);
    EmailSenderConfig emailSenderConfig = new EmailSenderConfig();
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
    emailSender = new EmailSender(handlebarsTemplateEmailSender, registrationConfig, uiConfigurationService);
    diffMatchPatch = new DiffMatchPatch();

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
    ArgumentCaptor<EmailContent> contentArgumentCapture = ArgumentCaptor.forClass(EmailContent.class);
    emailSender.sendEmail(registrationDetail, emailType);
    verify(rawEmailSender, times(1)).sendEmail(contentArgumentCapture.capture(), any(HashMap.class));
    EmailContent emailContent = contentArgumentCapture.getValue();

    Assert.assertNotNull(emailContent);
    Assert.assertEquals(fromEmailAddress, emailContent.getSource());
    expectedEmailHtmlString = expectedEmailHtmlString.replaceAll("\\r", "").replaceAll("\\n", "").replaceAll("    ", "");
    String actualString = emailContent.getContentHtml().replaceAll("\\r", "").replaceAll("\\n", "").replaceAll("    ", "");

    LinkedList<DiffMatchPatch.Diff> diff = diffMatchPatch.diffMain(expectedEmailHtmlString, actualString, false);
    Assert.assertEquals(1, diff.size());

    Assert.assertEquals(expectedEmailHtmlString, actualString);
    Assert.assertTrue(Strings.isNullOrEmpty(emailContent.getContentText()));
  }
}
