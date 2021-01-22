package com.inttra.mercury.registration.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.hibernate.validator.constraints.NotEmpty;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AssignUserRequest {

    @NotEmpty
    private String registrationId;

    @NonNull
    private Integer versionNumber;

    @NotEmpty
    private String assignToUserId;

    @NotEmpty
    private String assignToUserName;
}
