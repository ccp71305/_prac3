package com.inttra.mercury.booking.cargoscreen.processor.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown=true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Upsert {
    private String primaryKey;
    private String version;

    private List<CargoScreeningOutbound> cargoScreeningOutbound;

}
