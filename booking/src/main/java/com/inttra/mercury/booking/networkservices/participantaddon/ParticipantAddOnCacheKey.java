package com.inttra.mercury.booking.networkservices.participantaddon;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Getter
@ToString
public class ParticipantAddOnCacheKey {

    String inttraCompanyId;

    String addOnType;
}
