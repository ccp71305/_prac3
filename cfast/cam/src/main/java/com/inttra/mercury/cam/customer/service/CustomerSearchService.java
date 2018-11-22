package com.inttra.mercury.cam.customer.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.exceptions.NoInttraPrincipalInContextException;
import com.inttra.mercury.cam.core.model.Bucket;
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
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;

import java.util.List;
import java.util.Map;

@Singleton
@Slf4j
public class CustomerSearchService {
    private static final String PREFIX_MATCHER = ".prefix";
    private static final String WHITESPACE_CHARACTER = " ";
    private static final int AGGREGATION_SIZE = 1024;
    public static final String ES_NAME_FIRST_LETTER = "name.first_letter";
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
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

        BoolQueryBuilder queryBuilder = createQuery(input);

        if (StringUtils.isNotBlank(nameFirstLetter)) {
            queryBuilder.must(QueryBuilders.matchQuery(ES_NAME_FIRST_LETTER, nameFirstLetter));
        }

        if (onlyGlobalCustomers) {
            queryBuilder.filter(QueryBuilders.termQuery("globalParent", true));
            queryBuilder.mustNot(QueryBuilders.existsQuery("parentCustomerKey"));
        }

        searchSourceBuilder.size(size);
        searchSourceBuilder.from(from);
        searchSourceBuilder.query(queryBuilder);

        if (StringUtils.isBlank(input)) {
            searchSourceBuilder.sort("audit.lastModifiedDateUtc", SortOrder.DESC);
        }

        String query = searchSourceBuilder.toString();
        return elasticSearchRepository.search(ElasticSearchIndex.CUSTOMER.getIndexName(),
                ElasticSearchIndex.CUSTOMER.getIndexType(),
                query, Customer.class);
    }

    public List<Bucket> aggregateByNameFirstLetter(String searchInput) {
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.size(0);

        BoolQueryBuilder queryBuilder = createQuery(searchInput);
        searchSourceBuilder.query(queryBuilder);

        final String aggregationName = "headers";
        TermsAggregationBuilder termsAggregationBuilder = AggregationBuilders.terms(aggregationName)
                .size(AGGREGATION_SIZE)
                .order(Terms.Order.term(true))
                .field(ES_NAME_FIRST_LETTER);
        searchSourceBuilder.aggregation(termsAggregationBuilder);

        String query = searchSourceBuilder.toString();
        Map<String, List<Bucket>> bucketsByTerms = elasticSearchRepository.aggregateByTerms(
                ElasticSearchIndex.CUSTOMER.getIndexName(),
                ElasticSearchIndex.CUSTOMER.getIndexType(),
                query,
                aggregationName);

        return bucketsByTerms.values().stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Aggregation could not be executed."));
    }

    private int getGlobalParticipantId() {
        InttraPrincipal user = userContext.tryGetCurrentPrincipal()
                .orElseThrow(NoInttraPrincipalInContextException::new);
        return companyToParticipantResolver.getGlobalParticipantId(user.getCompanyId());
    }

    private BoolQueryBuilder createQuery(String input) {
        final int globalParticipantId = getGlobalParticipantId();
        TermQueryBuilder tenantQueryBuilder = QueryBuilders.termQuery("globalManagingParticipantId", globalParticipantId);
        BoolQueryBuilder mainQueryBuilder = QueryBuilders.boolQuery().filter(tenantQueryBuilder);

        if (StringUtils.isNotBlank(input)) {
            BoolQueryBuilder inputSearchQueryBuilder = QueryBuilders.boolQuery()
                    .should(createFieldMatchQuery("name", input))
                    .should(createFieldMatchQuery("alias", input));
            mainQueryBuilder.must(inputSearchQueryBuilder);
        }
        return mainQueryBuilder;
    }

    private BoolQueryBuilder createFieldMatchQuery(String fieldName, String input) {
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
