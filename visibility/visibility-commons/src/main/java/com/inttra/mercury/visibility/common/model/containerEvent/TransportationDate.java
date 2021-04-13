package com.inttra.mercury.visibility.common.model.containerEvent;

import com.inttra.mercury.visibility.common.model.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "TransportLocationDate")
/*
 * Swagger documentation has a conflict with existing TransportationDate
 * Need to rename Object name is swagger only.
 */
public class TransportationDate  {
    @ApiModelProperty(value = "Type of transportation date", required = true)
    private TransportationDateType dateType;

    @ApiModelProperty(value = "Local date/time", required = true)
    private Date dateTime;

    @ApiModelProperty(value = "True - Do not send in outbound. False - Send in outbound", hidden = true)
    private boolean ignoreForOutbound;
}
