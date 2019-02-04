package com.inttra.mercury.cam.bookingnotice.service.exception;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public final class ContainerDto {
    private Integer quantity;
    private Integer teuQuantity;
    private String containerCode;
    private String containerDescription;
}
