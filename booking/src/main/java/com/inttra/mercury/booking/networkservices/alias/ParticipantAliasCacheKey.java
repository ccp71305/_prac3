package com.inttra.mercury.booking.networkservices.alias;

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
public class ParticipantAliasCacheKey {

    Integer participantId;

    Integer ownerId;

    String aliasName;
}
