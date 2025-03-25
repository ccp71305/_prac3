package com.inttra.mercury.visibility.wm.config;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PremiumEventProvider {

    @NotNull
    private String name;
    @NotNull
    private String ownerNetworkParticipateId;
}
