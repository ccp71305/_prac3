package com.inttra.mercury.rates.contract.model.tm;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TMContainerDetail {
    private int quantity;
    private String containerType;
    private String containerSize;
    private String containerISOCode;
}
