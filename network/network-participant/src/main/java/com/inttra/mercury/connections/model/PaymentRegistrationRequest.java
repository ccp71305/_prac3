package com.inttra.mercury.connections.model;

import com.inttra.mercury.model.ParticipantIdentifier;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class PaymentRegistrationRequest {

    @NotNull
    private ParticipantIdentifier participantIdentifier;

    @NotNull
    @Positive
    private Integer userId;
}
