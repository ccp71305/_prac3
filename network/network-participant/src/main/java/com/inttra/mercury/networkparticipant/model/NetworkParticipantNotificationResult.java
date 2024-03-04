package com.inttra.mercury.networkparticipant.model;

import com.amazonaws.util.CollectionUtils;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.email.model.EmailContent;
import com.inttra.mercury.email.model.EmailSendResult;
import com.inttra.mercury.email.service.EmailResultCollector;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class NetworkParticipantNotificationResult {
    private List<String> recipientsWithSuccessFullDeliveries;
    private List<String> recipientsWithFailedDeliveries;
    private List<Exception> exceptions;
    private EmailContent emailContent;

    @JsonIgnore
    private boolean emailContentLoaded;

    public void addEmailSendResult(EmailResultCollector<EmailSendResult> emailResultCollector) {
        if(emailResultCollector != null) {

            // set if null
            this.recipientsWithSuccessFullDeliveries = this.recipientsWithSuccessFullDeliveries == null ? new ArrayList<>() : this.recipientsWithSuccessFullDeliveries;
            this.recipientsWithFailedDeliveries = this.recipientsWithFailedDeliveries == null ? new ArrayList<>(): this.recipientsWithFailedDeliveries;
            this.exceptions = this.exceptions == null ? new ArrayList<>() : this.exceptions;

            if(!CollectionUtils.isNullOrEmpty(emailResultCollector.getSucceededEmailList())) {
                this.recipientsWithSuccessFullDeliveries.addAll(emailResultCollector.getSucceededEmailList().stream().map(EmailSendResult::getEmailAddress).collect(Collectors.toList()));
            }

            if(!CollectionUtils.isNullOrEmpty(emailResultCollector.getFailedEmailList())) {
                this.recipientsWithFailedDeliveries.addAll(emailResultCollector.getFailedEmailList().stream().map(EmailSendResult::getEmailAddress).collect(Collectors.toList()));
                this.exceptions.addAll(emailResultCollector.getFailedEmailList().stream().map(EmailSendResult::getException).collect(Collectors.toList()));
            }

            if(!this.emailContentLoaded) {
                CollectionUtils.mergeLists(emailResultCollector.getSucceededEmailList(), emailResultCollector.getFailedEmailList())
                        .stream().filter(Objects::nonNull)
                        .findFirst().ifPresent(emailSendResult -> {
                            if(emailSendResult.getEmailContent() != null) {
                                this.emailContent = EmailContent.builder()
                                        .source(emailSendResult.getEmailContent().getSource())
                                        .subject(emailSendResult.getEmailContent().getSubject())
                                        .contentHtml(emailSendResult.getEmailContent().getContentHtml())
                                        .contentText(emailSendResult.getEmailContent().getContentText())
                                        .replyToAddress(emailSendResult.getEmailContent().getReplyToAddress())
                                        .build();
                                this.emailContentLoaded = true;
                            }
                        });
            }
        }
    }
}
