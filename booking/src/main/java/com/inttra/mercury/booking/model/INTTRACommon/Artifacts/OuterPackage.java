package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class OuterPackage {
    @Valid
    private PackageDetails packageDetails;
}
