package com.inttra.mercury.xlog.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class XlogCode {

    @NotNull
    private int codeId;

    @NotNull
    private String description;

    @NotNull
    private String detail;

    @NotNull
    private int severityId;

    @NotNull
    private int groupId;

}
