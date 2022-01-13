package com.inttra.mercury.vas.model.inttra.response;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Standard error reporting model for HAPAG-LLYOD request
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "Standard error reporting model for a Real Time Vessel Space Visibility requests")
public class ErrorResponse {

    private String type;

    private String title;

    private Integer statusCode;

    private String reasonPhrase;

    private String detail;

    private String globalTransactionId;

    private List<InvalidParameter> invalidParameters;
}
