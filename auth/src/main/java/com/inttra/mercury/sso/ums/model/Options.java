package com.inttra.mercury.sso.ums.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.utils.misc.Constants;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@JsonIgnoreProperties(ignoreUnknown = true)
public class Options {
    @NotEmpty
    @NotNull
    @Pattern(regexp = Constants.REGEX_UMS_OPTIONS_FORMAT, message = "Invalid format")
    private String format;

    @NotNull
    private Integer totalSize;

    @NotNull
    private List<Option> options;
}
