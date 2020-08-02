package com.inttra.mercury.auth.config.assertion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.util.List;
import java.util.Objects;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class Customization {

    @NonNull
    private CustomizationType customizationType;

    private List<CustomizationParameter> parameters;

    public String getCustomizationNamedParameterValue(String parameterName) {
        if (this.parameters != null && !this.parameters.isEmpty()) {
            return this.parameters.stream().filter(Objects::nonNull)
                    .filter(parameter -> parameterName.equalsIgnoreCase(parameter.getName()))
                    .filter(Objects::nonNull).map(CustomizationParameter::getValue).findFirst().orElse(null);
        }
        return null;
    }
}
