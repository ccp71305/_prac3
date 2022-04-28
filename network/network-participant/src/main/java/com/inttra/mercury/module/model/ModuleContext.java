package com.inttra.mercury.module.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ModuleContext {

    private ModuleType moduleType;

    private boolean multiSelect;

    private List<ContextCode> contextCodes;
}
