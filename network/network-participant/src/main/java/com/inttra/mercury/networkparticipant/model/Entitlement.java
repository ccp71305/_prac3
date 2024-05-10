package com.inttra.mercury.networkparticipant.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Entitlement {

    @NotNull
    private Integer networkParticipantId;

    @NotNull
    private ModuleType module;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date effectiveStartDateUtc;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date effectiveEndDateUtc;

    private List<SubModuleEntitlement> subModules;


    public static List<Entitlement> getDefaultEntitlements() {
        return Arrays.asList(Entitlement.builder().module(ModuleType.VAS).build(),
                Entitlement.builder().module(ModuleType.Rates).build(),
                Entitlement.builder().module(ModuleType.ContainerEvent).build());
    }
}
