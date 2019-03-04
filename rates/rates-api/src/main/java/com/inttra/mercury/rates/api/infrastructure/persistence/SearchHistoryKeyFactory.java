package com.inttra.mercury.rates.api.infrastructure.persistence;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.domain.model.SearchHistory;

@Singleton
public class SearchHistoryKeyFactory {
    public String createHashKey(SearchHistory searchHistory) {
        return searchHistory.getGlobalParticipantId() + "|" + searchHistory.getUserId();
    }

    public String createHashKey(Integer globalParticipantId, Integer userId) {
        return globalParticipantId + "|" + userId;
    }
}
