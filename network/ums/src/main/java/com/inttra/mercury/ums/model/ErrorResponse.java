package com.inttra.mercury.ums.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.ums.model.user.UserSelection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ErrorResponse {
    private List<Object> errors;
    private List<UserSelection> errorSelection;

    @JsonIgnore
    public void addError(String errorMessage) {
        if (errors == null) {
            errors = new ArrayList<>();
        }
        errors.add(errorMessage);
    }
}
