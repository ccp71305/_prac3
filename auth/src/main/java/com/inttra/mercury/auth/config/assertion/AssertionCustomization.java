package com.inttra.mercury.auth.config.assertion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AssertionCustomization {

    @NotNull
    private String spEntityId;

    private List<Customization> customizations;
}
