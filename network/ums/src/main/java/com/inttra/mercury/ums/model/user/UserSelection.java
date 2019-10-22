package com.inttra.mercury.ums.model.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import javax.validation.Valid;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@EqualsAndHashCode
public class UserSelection {

    @NonNull
    @Valid
    private String appRefId;

    @NonNull
    @Valid
    private String workflowId;

    @NonNull
    @Valid
    private List<UserAttributeSelection> attributes;
}
