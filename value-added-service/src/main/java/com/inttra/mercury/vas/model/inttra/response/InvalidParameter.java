package com.inttra.mercury.vas.model.inttra.response;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "Invalid parameters from request to carrier")
public class InvalidParameter {

    private String path;
    private String msg;
    private String msgKey;
}
