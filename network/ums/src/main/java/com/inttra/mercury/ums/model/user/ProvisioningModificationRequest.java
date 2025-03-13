package com.inttra.mercury.ums.model.user;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;



@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProvisioningModificationRequest {
    private UserSelection oldSelection;
    private UserSelection newSelection;
}