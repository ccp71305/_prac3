package com.inttra.mercury.visibility.model.containerEvent;

import com.inttra.mercury.visibility.model.Date;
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
@ApiModel
public class TransportationDate  {
    @ApiModelProperty(value = "Type of transportation date", required = true)
    private TransportationDateType dateType;

    @ApiModelProperty(value = "Local date/time", required = true)
    private Date dateTime;
}
