package com.inttra.mercury.eblproviders.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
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
     * Code/value of the eBL provider (e.g., "WL", "CC", "BO")
     */
    @NotBlank(message = "EBL provider value cannot be blank")
    @Size(max = 64, message = "EBL provider value cannot exceed 64 characters")
    private String value;

    @Override
    public String toString() {
        return String.format("name: %s, value: %s",
                this.name == null ? "" : this.name,
                this.value == null ? "" : this.value);
    }
}

