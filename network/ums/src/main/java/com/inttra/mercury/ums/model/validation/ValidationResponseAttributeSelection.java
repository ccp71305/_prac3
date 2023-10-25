package com.inttra.mercury.ums.model.validation;

import com.inttra.mercury.ums.model.Options.Option;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import jakarta.validation.Valid;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValidationResponseAttributeSelection {

    @NonNull
    @Valid
    private String attributeId;

    @NonNull
    @Valid
    private List<Option> options;
}
