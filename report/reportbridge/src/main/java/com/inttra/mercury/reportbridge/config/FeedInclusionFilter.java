package com.inttra.mercury.reportbridge.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FeedInclusionFilter {

    private boolean enabled;
    private FeedInclusionFilterType filterType;
    private List<String> parameterValues;

}
