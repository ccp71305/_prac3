package com.inttra.mercury.visibility.inbound.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ProcessRequest {
    private boolean isReprocess = false;
    private String containerEventId;
    @NotEmpty
    @NotNull
    private List<String> containerEventIds = new ArrayList<>();
    private List<String> subscriptionIds = new ArrayList<>();
    private boolean processWatermillAlone = false;
    private boolean disableWatermillProcessing = false;
}
