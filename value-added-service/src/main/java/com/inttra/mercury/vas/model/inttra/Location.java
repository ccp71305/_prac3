package com.inttra.mercury.vas.model.inttra;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *  This represents Location with location name, code and type
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "This represents Schedule Details sent by a carrier")
public class Location {

    private String code;
    private String codeType = "UNLOC";
    private String name;
}
