package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarksAndNumber {
    private List<String> marks = new ArrayList<>();
}
