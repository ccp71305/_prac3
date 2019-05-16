package com.inttra.mercury.common.networkservices.participant.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(value = {"networkParticipantId"}, ignoreUnknown = true)
public class ParticipantModule {

    private int id;

    @JsonIgnore
    private int networkParticipantId;

    private String module;

    private Boolean migrated;

    @Size(max = 35)
    private String lastModifiedBy;
}
