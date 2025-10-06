package com.inttra.mercury.ums.model.validation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddSelectionsErrorResponse {
    private List<String> errors;
    private List<ErrorSelection> errorSelections;
}

