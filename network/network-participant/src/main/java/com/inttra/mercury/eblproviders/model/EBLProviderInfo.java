package com.inttra.mercury.eblproviders.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EBLProviderInfo {

    /**
     * Display name of the eBL provider (e.g., "WAVE BL", "CMA CGM", "Bolero")
     */
    @NotBlank(message = "EBL provider name cannot be blank")
    @Size(max = 128, message = "EBL provider name cannot exceed 128 characters")
    private String name;

    /**
     * INTTRA code of the eBL provider (e.g., "WL", "CC", "BO")
     */
    @NotBlank(message = "INTTRA code cannot be blank")
    @Size(max = 64, message = "INTTRA code cannot exceed 64 characters")
    private String inttraCode;

    /**
     * DCSA code of the eBL provider (e.g., "DCSA-WL", "DCSA-CC", "DCSA-BO")
     */
    @NotBlank(message = "DCSA code cannot be blank")
    @Size(max = 64, message = "DCSA code cannot exceed 64 characters")
    private String dcsaCode;

    /**
     * Preferred code type for this provider (INTTRA or DCSA)
     */
    @NotNull(message = "Preferred EBL code type is required")
    private PreferredEblCodeType preferredEblCodeType;
}

