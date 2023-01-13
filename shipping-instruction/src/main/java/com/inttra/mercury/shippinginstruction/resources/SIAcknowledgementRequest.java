package com.inttra.mercury.shippinginstruction.resources;

import com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class SIAcknowledgementRequest {
    private String siInttraReference;
    private SIAcknowledgementStatus status;
}
