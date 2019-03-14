package com.inttra.mercury.rates.api.domain.model;

import java.util.Objects;
import java.util.function.Predicate;

public class EqualSearchQuerySpecification implements Predicate<SearchQuery> {
    private final SearchQuery sourceSearchQuery;

    public EqualSearchQuerySpecification(SearchQuery sourceSearchQuery) {
        this.sourceSearchQuery = sourceSearchQuery;
    }

    @Override
    public boolean test(SearchQuery searchQuery) {
        return Objects.equals(sourceSearchQuery.getDestination(), searchQuery.getDestination())
                && Objects.equals(sourceSearchQuery.getOrigin(), searchQuery.getOrigin())
                && Objects.equals(sourceSearchQuery.getEffectiveFrom(), searchQuery.getEffectiveFrom())
                && Objects.equals(sourceSearchQuery.getEffectiveUntil(), searchQuery.getEffectiveUntil());
    }
}
