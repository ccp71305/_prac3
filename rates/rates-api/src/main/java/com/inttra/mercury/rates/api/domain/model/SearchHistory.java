package com.inttra.mercury.rates.api.domain.model;

import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import static com.google.common.base.Preconditions.checkNotNull;

public class SearchHistory {
    private static final int MAX_AMOUNT_OF_STORED_QUERIES = 12;

    @Getter
    private Integer globalParticipantId;

    @Getter
    private Integer userId;

    @Getter
    private Integer version;

    private LinkedList<SearchQuery> queries;

    public List<SearchQuery> getQueries() {
        return Collections.unmodifiableList(queries);
    }

    public SearchHistory(Integer globalParticipantId, Integer userId) {
        this(globalParticipantId, userId, null, new LinkedList<>());
    }

    public SearchHistory(Integer globalParticipantId, Integer userId, Integer version, LinkedList<SearchQuery> queries) {
        this.globalParticipantId = checkNotNull(globalParticipantId, "globalParticipantId");
        this.userId = checkNotNull(userId, "userId");
        this.version = version;
        this.queries = checkNotNull(queries, "queries");
    }

    public void addQuery(SearchQuery searchQuery) {
        Optional<SearchQuery> existingEqualSearchQuery = queries.stream()
                .filter(new EqualSearchQuerySpecification(searchQuery)).findFirst();
        existingEqualSearchQuery.ifPresent(query -> queries.remove(query));

        while (queries.size() >= MAX_AMOUNT_OF_STORED_QUERIES) {
            queries.removeLast();
        }

        queries.addFirst(searchQuery);
    }
}
