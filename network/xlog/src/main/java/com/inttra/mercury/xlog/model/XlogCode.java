package com.inttra.mercury.xlog.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class XlogCode {

    private int codeId;
    private String description;
    private String detail;
    private int severityId;
    private int groupId;

}
