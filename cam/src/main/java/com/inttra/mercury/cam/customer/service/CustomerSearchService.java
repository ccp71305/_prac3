package com.inttra.mercury.cam.customer.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.exceptions.NoInttraPrincipalInContextException;
import com.inttra.mercury.cam.core.model.PaginatedResult;
import com.inttra.mercury.cam.core.service.es.ElasticSearchIndex;
import com.inttra.mercury.cam.core.service.es.ElasticSearchRepository;
import com.inttra.mercury.cam.core.service.external.CachingCompanyToParticipantResolver;
import com.inttra.mercury.cam.customer.model.Customer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.TermQueryBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;

@Singleton
@Slf4j
public class CustomerSearchService {
    private static final String PREFIX_MATCHER = ".prefix";
    private static final String WHITESPACE_CHARACTER = " ";
    private final CachingCompanyToParticipantResolver companyToParticipantResolver;
    private final ElasticSearchRepository elasticSearchRepository;
    private final InttraSecurityContext userContext;

    @Inject
    public CustomerSearchService(CachingCompanyToParticipantResolver companyToParticipantResolver, ElasticSearchRepository elasticSearchRepository, InttraSecurityContext userContext) {
        this.companyToParticipantResolver = companyToParticipantResolver;
        this.userContext = userContext;
        this.elasticSearchRepository = elasticSearchRepository;
    }

    public PaginatedResult<Customer> findCustomers(String input, String nameFirstLetter, boolean onlyGlobalCustomers, Integer from, Integer size) {
        InttraPrincipal user = userContext.tryGetCurrentPrincipal()
                .orElseThrow(NoInttraPrincipalInContextException::new);
        final int globalParticipantId = companyToParticipantResolver.getGlobalParticipantId(user.getCompanyId());

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

        TermQueryBuilder tenantQuery = QueryBuilders.termQuery("globalManagingParticipantId", globalParticipantId);
        BoolQueryBuilder mainQuery = QueryBuilders.boolQuery()
                .filter(tenantQuery);

        if (StringUtils.isNotBlank(nameFirstLetter)) {
            mainQuery.must(QueryBuilders.matchQuery("name.first_letter", nameFirstLetter));
        }
        if (StringUtils.isNotBlank(input)) {
            BoolQueryBuilder inputSearchQuery = QueryBuilders.boolQuery()
                    .should(getMatchQuery("name", input))
                    .should(getMatchQuery("alias", input));
            mainQuery.must(inputSearchQuery);
        }
        if (onlyGlobalCustomers) {
            mainQuery.filter(QueryBuilders.termQuery("globalParent", true));
            mainQuery.mustNot(QueryBuilders.existsQuery("parentCustomerKey"));
        }
        searchSourceBuilder.size(size);
        searchSourceBuilder.from(from);
        searchSourceBuilder.query(mainQuery);

        if (StringUtils.isBlank(input)) {
            searchSourceBuilder.sort("audit.lastModifiedDateUtc", SortOrder.DESC);
        }
        String query = searchSourceBuilder.toString();
        return elasticSearchRepository.search(ElasticSearchIndex.CUSTOMER.getIndexName(),
                ElasticSearchIndex.CUSTOMER.getIndexType(),
                query, Customer.class);
    }

    private BoolQueryBuilder getMatchQuery(String fieldName, String input) {
        final int lastWhitespaceIdx = input.lastIndexOf(WHITESPACE_CHARACTER);

        if (lastWhitespaceIdx == -1) {
            return QueryBuilders.boolQuery()
                    .must(QueryBuilders.matchQuery(fieldName + PREFIX_MATCHER, input));
        } else {
            final String leadingWords = input.substring(0, lastWhitespaceIdx);
            final String lastWord = input.substring(lastWhitespaceIdx);
            if (StringUtils.isBlank(lastWord)) {
                return QueryBuilders.boolQuery()
                        .must(QueryBuilders.matchPhraseQuery(fieldName, leadingWords));
            } else {
                return QueryBuilders.boolQuery()
                        .must(QueryBuilders.matchPhraseQuery(fieldName, leadingWords))
                        .must(QueryBuilders.matchQuery(fieldName + PREFIX_MATCHER, lastWord));
            }
        }
    }
}
