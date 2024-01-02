package com.inttra.mercury.ums.model.Options;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.ums.misc.Constants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public class Options {
    @NonNull
    @Valid
    @Pattern(regexp = Constants.REGEX_UMS_OPTIONS_FORMAT, message = "Invalid format")
    private String format;

    @NonNull
    @Valid
    private Integer totalSize;

    @NonNull
    @Valid
    private Set<Option> options;
}
