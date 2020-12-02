package com.inttra.mercury.visibility.model.containerEvent;

import com.inttra.mercury.visibility.model.Date;
import io.swagger.annotations.ApiModel;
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
    private TransportationDateType transportationDateType;
    private Date transportationDateTime;
}
