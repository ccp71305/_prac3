package com.inttra.mercury.oceanschedules.process.commons.networkservices.subscription.model;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
@Getter
@Builder
public class SubscriptionRequest {
    private final List<Integer> participantIds;
    private final String contextCode;
}
