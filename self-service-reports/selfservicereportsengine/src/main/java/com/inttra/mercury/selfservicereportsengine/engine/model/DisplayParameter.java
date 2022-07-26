package com.inttra.mercury.selfservicereportsengine.engine.model;

import com.inttra.mercury.selfservicereportsengine.engine.output.excel.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class DisplayParameter {

    @Column(index = 0, header = "Parameter Name", columnWidth = 30)
    private String name;

    @Column(index = 1, header = "Parameter Value", columnWidth = 30)
    private String value;
}
