package com.inttra.mercury.common.networkservices.integrationprofileformat;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
public class IntegrationProfileFormatList {
    private List<IntegrationProfileFormat> integrationProfileFormats;
}
