package com.inttra.mercury.configurationservice.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Builder
public class    UIConfigurationEntry {

    @NotBlank(message = "Configuration name is required and cannot be empty")
    @Size(min = 1, max = 120, message = "Configuration name must be between 1 and 120 characters")
    private String name;

    @NotBlank(message = "Configuration value is required and cannot be empty")
    @Size(min = 1, max = 120, message = "Configuration value must be between 1 and 120 characters")
    private String value;
}
