package com.inttra.mercury.vas.model.inttra.response;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * This represents response to routing request sent by a carrier
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "This represents response to routing request sent by a carrier")
public class RoutingsResponse {

    List<RoutingsDetails> routings;
    private String id;
    private String carrierUniqueResponseId;
    private ErrorResponse error;
}
