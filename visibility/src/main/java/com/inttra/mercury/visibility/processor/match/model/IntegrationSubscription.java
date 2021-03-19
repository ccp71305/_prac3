package com.inttra.mercury.visibility.processor.match.model;

import com.inttra.mercury.subscription.model.Subscription;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IntegrationSubscription {
    private String integrationProfileId;
    private String integrationProfileFormatId;
    private Subscription subscription;
}
