package com.inttra.mercury.booking.model.Common.Artifacts;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Min;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Error {

    @Min(0)
    private String code;

    @Min(0)
    private String description;
}
