package com.inttra.mercury.booking.model;

import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import com.inttra.mercury.booking.validation.ValidationError;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailContext {

    private String originalInttraReferenceNumber;
    private List<Action> emailActions;
    private List<TranslatedDiff> diff;
    private boolean includeHTMLAttachment;
    private List<ValidationError> errors;
    private Integer subscriptionCompanyId;
    private boolean sendLegalTerms;
    private boolean removeNestedEmailFlag;
    private Integer bookingVersionNumber;
    private Channel channel;
}
