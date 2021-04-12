package com.inttra.mercury.visibility.matcher.config;

import com.inttra.mercury.visibility.common.config.VisibilityApplicationConfig;

public class VisibilityMatcherApplicationConfig extends VisibilityApplicationConfig{

    private MatcherProcessorConfig matcherProcessorConfig;
    public MatcherProcessorConfig getMatcherProcessorConfig() {
        return this.matcherProcessorConfig;
    }
    public void setMatcherProcessorConfig(MatcherProcessorConfig matcherProcessorConfig) {
        this.matcherProcessorConfig = matcherProcessorConfig;
    }
}
