package com.inttra.mercury.users.model;

import com.inttra.mercury.auth.model.PasswordValidation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ChangePasswordResponse {

    public static String CHANGE_PWD_RESP_STATUS_SUCCESS  = "SUCCESS";
    public static String CHANGE_PWD_RESP_STATUS_FAILURE  = "FAILURE";

    private List<PasswordValidation> passwordValidations;
    public String getStatus()  {
         if(passwordValidations != null && passwordValidations.stream().allMatch(pValidation -> pValidation.isValidationStatus())) {
             return CHANGE_PWD_RESP_STATUS_SUCCESS;
         }
         return CHANGE_PWD_RESP_STATUS_FAILURE;
    }
}
