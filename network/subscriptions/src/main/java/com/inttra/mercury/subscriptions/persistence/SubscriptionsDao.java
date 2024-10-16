package com.inttra.mercury.subscriptions.persistence;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.database.DatabaseUtils;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.security.Encryptor;
import com.inttra.mercury.subscriptions.config.SubscriptionConfig;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.SubscriptionSearchAttributes;
import com.inttra.mercury.subscriptions.model.Subscriptions;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.subscriptions.model.Subscription.SUBSCRIPTION_MODULE_FTP_ID_INDEX;
import static com.inttra.mercury.subscriptions.model.Subscription.SUBSCRIPTION_MODULE_INDEX;
import static com.inttra.mercury.subscriptions.model.Subscription.SUBSCRIPTION_MODULE_COMPANY_ID_INDEX;
import static com.inttra.mercury.subscriptions.model.Subscription.SUBSCRIPTION_MODULE_EDI_ID_INDEX;
import static com.inttra.mercury.subscriptions.model.Subscription.SUBSCRIPTION_SORT_BY_COMPANY_ID;
import static com.inttra.mercury.subscriptions.model.Subscription.SUBSCRIPTION_SORT_BY_EDI_ID;
import static com.inttra.mercury.subscriptions.model.Subscription.SUBSCRIPTION_SORT_BY_NAME;
import static com.inttra.mercury.subscriptions.model.Subscription.SUBSCRIPTION_SORT_BY_FTP_ID;
import static com.inttra.mercury.subscriptions.model.Subscription.SUBSCRIPTION_SORT_BY_MODULETYPE;

@Slf4j
public class SubscriptionsDao extends DynamoDBCrudRepository<Subscription, DynamoHashKey<String>> {

    private final ParameterStoreLookup parameterStoreLookup;
    private final Encryptor encryptor;
    private static int lastModifiedIndex = 0;

    @Inject
    public SubscriptionsDao(DynamoDBMapper dynamoDBMapper,
                            DynamoDBMapperConfig dynamoDBMapperConfig,
                            SubscriptionConfig subscriptionConfig,
                            ParameterStoreLookup parameterStoreLookup,
                            AmazonDynamoDB amazonDynamoDB) {
        super(dynamoDBMapper,
            dynamoDBMapperConfig,
            DynamoRepositoryConfig
                .builder()
                .domainType(Subscription.class)
                .build(),
                amazonDynamoDB
        );
        this.parameterStoreLookup = parameterStoreLookup;
        this.encryptor = createEncryptor(subscriptionConfig);
    }

    @Override
    public Subscription save(Subscription entity) {
        Subscription encryptedSubscription = encryptSubscription(entity);
        return decryptSubscription(super.save(encryptedSubscription));
    }

    public List<Subscription> findAll(ModuleType moduleType) {
        List<Subscription> subscriptions = query(SUBSCRIPTION_MODULE_INDEX,
            moduleType.name(), null, "moduleType = :hashKeyValue");
        return subscriptions
                .stream()
                .map(s -> findOne(s).orElse(null))
                .map(subscription -> {
                    if (subscription != null) {
                        return decryptSubscription(subscription);
                    }
                    return null;
                })
                .collect(Collectors.toList());
    }

    /**
     * To get list of Subscription based on search criteria.
     *
     * @param searchAttribute
     * @return List of Subscription
     * */
    public Subscriptions searchSubscriptions(SubscriptionSearchAttributes searchAttribute) {
        Subscriptions subscriptions = Subscriptions.builder()
                                                    .offSet(searchAttribute.getOffset())
                                                    .build();

        String selectStatement = prepareSelectQueryStatement(searchAttribute);
        List<Subscription> subscriptionListFromGSI = queryWithSelectStatement(selectStatement, null);

        List<Subscription> results = findAll(subscriptionListFromGSI.stream()
                                                .filter(Objects::nonNull)
                                                .distinct()
                                                .collect(Collectors.toList()));
        // results = sortSubscription(results, searchAttribute);
        subscriptions.setTotal(results.size());
        subscriptions.setResults(results);
        subscriptions.setBatchSize(subscriptions.getResults().size());

        return subscriptions;
    }

    public Subscriptions searchSubscriptions(SubscriptionSearchAttributes searchAttribute, int counter) {
        Subscriptions subscriptions = Subscriptions.builder()
                .offSet(searchAttribute.getOffset())
                .build();

        String selectStatement = prepareSelectQueryStatement(searchAttribute);

        List<Subscription> subscriptionListFromGSI = queryWithSelectStatement(selectStatement, null);
        int endIndex = Math.min(counter*4 +4, subscriptionListFromGSI.size());

        if(counter ==0){
            lastModifiedIndex = 0;
        }

        if(lastModifiedIndex >= subscriptionListFromGSI.size()){
            return Subscriptions.builder().total(0).batchSize(0).results(Collections.emptyList()).build();
        }

        List<Subscription> result = subscriptionListFromGSI.subList(lastModifiedIndex, endIndex);
        List<Subscription> results = findAll(result.stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList()));
        lastModifiedIndex += 4;
        return Subscriptions.builder().total(results.size()).batchSize(result.size()).results(results).build();
    }

    /**
     * To prepare select query based on subscription search criteria.
     *
     * @param searchAttribute
     * @return List of Subscription
     * */
    private String prepareSelectQueryStatement(SubscriptionSearchAttributes searchAttribute) {

        String searchStatement = "Select * from " + this.getOverriddenTableName() + ".";

        if (searchAttribute.getInttraCompanyId() != null && searchAttribute.getInttraCompanyId() > 0) {
            searchStatement = searchStatement + SUBSCRIPTION_MODULE_COMPANY_ID_INDEX
                    + " where inttraCompanyId in [ " + searchAttribute.getInttraCompanyId();
            if (searchAttribute.getIsChildIncluded() && null != searchAttribute.getRelatedCompanyIds()
                    && searchAttribute.getRelatedCompanyIds().size() > 0) {
                searchStatement = searchStatement + ", "
                        + searchAttribute.getRelatedCompanyIds() .stream()
                                .map(String::valueOf)
                                .distinct()
                                .collect(Collectors.joining(","));
            }
            searchStatement = searchStatement + " ]";

        } else if (searchAttribute.getGlobalId() != null && searchAttribute.getGlobalId() > 0) {
            searchStatement = searchStatement + SUBSCRIPTION_MODULE_COMPANY_ID_INDEX
                    + " where inttraCompanyId in [ " + searchAttribute.getGlobalId();
            if (null != searchAttribute.getRelatedCompanyIds() && searchAttribute.getRelatedCompanyIds().size() > 0) {
                searchStatement = searchStatement + ", "
                        + searchAttribute.getRelatedCompanyIds() .stream()
                                .map(String::valueOf)
                                .distinct()
                                .collect(Collectors.joining(","));
            }
            searchStatement = searchStatement + " ]";

        } else if (!Strings.isNullOrEmpty(searchAttribute.getEdiId())) {
            searchStatement = searchStatement + SUBSCRIPTION_MODULE_EDI_ID_INDEX;
            searchStatement = searchStatement + " where ediId = '" + searchAttribute.getEdiId() + "'";
        } else if (!Strings.isNullOrEmpty(searchAttribute.getFtpId())) {
            searchStatement = searchStatement + SUBSCRIPTION_MODULE_FTP_ID_INDEX;
            searchStatement = searchStatement + " where ftpId = '" + searchAttribute.getFtpId() + "'";
        }

        if (searchAttribute.getModule() != null && !Strings.isNullOrEmpty(searchAttribute.getModule().name())) {
            searchStatement = searchStatement + " and moduleType = '" + searchAttribute.getModule().name() + "'";
        }

        log.info("searchStatement  " + searchStatement);
        return searchStatement;
    }

    /**
     * To sort subscription list based on sort field. Default sort field is subscription name.
     *
     * @param subscriptions
     * @param searchAttribute
     * @return List of Subscription
     * */
    private List<Subscription> sortSubscription(List<Subscription> subscriptions,
                                                SubscriptionSearchAttributes searchAttribute) {
        if (Strings.isNullOrEmpty(searchAttribute.getSortField())) {
            searchAttribute.setSortField(SUBSCRIPTION_SORT_BY_NAME);
        }

        Comparator<Subscription> subscriptionComparator = null;

        switch(searchAttribute.getSortField()) {
            case SUBSCRIPTION_SORT_BY_COMPANY_ID:
                subscriptionComparator = Comparator.comparingInt(Subscription::getInttraCompanyId);
                break;

            case SUBSCRIPTION_SORT_BY_EDI_ID:
                subscriptionComparator = Comparator.comparing(Subscription::getEdiId, String.CASE_INSENSITIVE_ORDER);
                break;

            case SUBSCRIPTION_SORT_BY_FTP_ID:
                subscriptionComparator = Comparator.comparing(Subscription::getFtpId, String.CASE_INSENSITIVE_ORDER);
                break;

            case SUBSCRIPTION_SORT_BY_MODULETYPE:
                subscriptionComparator = Comparator.comparing(Subscription::getModuleType);
                break;

            default:
                subscriptionComparator = Comparator.comparing(Subscription::getName, String.CASE_INSENSITIVE_ORDER);
                subscriptions = subscriptions.stream().filter(item -> !Strings.isNullOrEmpty(item.getName())).collect(Collectors.toList());
                break;
        }

        if(!Strings.isNullOrEmpty(searchAttribute.getSortOrder()) && "desc".equalsIgnoreCase(searchAttribute.getSortOrder())) {
            subscriptionComparator =  subscriptionComparator.reversed();
        }

        return subscriptions.stream().sorted(subscriptionComparator).collect(Collectors.toList());
    }


    public List<Subscription> findByModuleAndCompanyId(ModuleType moduleType, int companyId, boolean includeInActive) {
        List<Subscription> subscriptions = query(SUBSCRIPTION_MODULE_COMPANY_ID_INDEX,
            new AttributeValue().withN(String.valueOf(companyId)), new AttributeValue().withS(moduleType.name()),
            "inttraCompanyId = :hashKeyValue and moduleType = :sortKeyValue");

        if (includeInActive) {
            return subscriptions
                    .stream()
                    .map(s -> findOne(s).orElse(null))
                    .map(subscription -> {
                        if (subscription != null) {
                            return decryptSubscription(subscription);
                        }
                        return null;
                    })
                    .collect(Collectors.toList());
        }
        return subscriptions
                .stream()
                .map(s -> findOne(s).orElse(null))
                .filter(s -> s != null && s.getActiveFlag()) // get only Active Subscriptions.
                .map(subscription -> {
                    return decryptSubscription(subscription);
                })
                .collect(Collectors.toList());
    }

    public List<Subscription> findByEdiId(ModuleType moduleType, String ediId, boolean includeInActive) {
        List<Subscription> subscriptions = query(Subscription.SUBSCRIPTION_MODULE_EDI_ID_INDEX,
                new AttributeValue().withS(ediId), null,
                "ediId = :hashKeyValue");

        if (includeInActive) {
            return subscriptions
                    .stream()
                    .map(s -> findOne(s).orElse(null))
                    .filter(s -> s != null && s.getModuleType().equals(moduleType))
                    .map(this::decryptSubscription)
                    .collect(Collectors.toList());
        }
        return subscriptions
                .stream()
                .map(s -> findOne(s).orElse(null))
                .filter(s -> s != null && s.getActiveFlag() && s.getModuleType().equals(moduleType)) // get only Active Subscriptions.
                .map(this::decryptSubscription)
                .collect(Collectors.toList());
    }

    public List<Subscription> findByFtpId(ModuleType moduleType, String ftpId, boolean includeInActive) {
        List<Subscription> subscriptions = query(Subscription.SUBSCRIPTION_MODULE_FTP_ID_INDEX,
                new AttributeValue().withS(ftpId), null,
                "ftpId = :hashKeyValue");

        if (includeInActive) {
            return subscriptions
                    .stream()
                    .map(s -> findOne(s).orElse(null))
                    .filter(s -> s != null && s.getModuleType().equals(moduleType))
                    .map(this::decryptSubscription)
                    .collect(Collectors.toList());
        }
        return subscriptions
                .stream()
                .map(s -> findOne(s).orElse(null))
                .filter(s -> s != null && s.getActiveFlag() && s.getModuleType().equals(moduleType)) // get only Active Subscriptions.
                .map(this::decryptSubscription)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Subscription> findOne(DynamoHashKey<String> hashKey) {
        return super.findOne(hashKey).map(subscription -> {
            return decryptSubscription(subscription);
        });
    }

    private Encryptor createEncryptor(SubscriptionConfig subscriptionConfig) {
        if (subscriptionConfig == null) {
            throw new IllegalArgumentException("Subscription Configuration was not provided");
        }
        String password = parameterStoreLookup.lookup(subscriptionConfig.getPasswordKey());
        String salt = parameterStoreLookup.lookup(subscriptionConfig.getSaltKey());
        return new Encryptor(password, salt);
    }

    private Subscription encryptSubscription(Subscription subscription) {
        if (subscription.getActions() != null) {
            subscription.getActions().forEach(action -> {
                if (action.getSecure() != null && action.getSecure() && action.getActionParameters() != null) {
                    action.getActionParameters().forEach(actionParameter -> {
                        actionParameter.setValue(encryptor.encrypt(actionParameter.getValue()));
                    });
                }
            });
        }
        return subscription;
    }

    private Subscription decryptSubscription(Subscription subscription) {
        if (subscription.getActions() != null) {
            subscription.getActions().forEach(action -> {
                if (action.getSecure() != null && action.getSecure() && action.getActionParameters() != null) {
                    action.getActionParameters().forEach(actionParameter -> {
                        try {
                            actionParameter.setValue(encryptor.decrypt(actionParameter.getValue()));
                        } catch (Exception e) {
                            log.error("Could not decrypt value {} for subscription {}. Retrieving without decryption.", actionParameter.getValue(), subscription, e);
                        }
                    });
                }
            });
        }
        return subscription;
    }
}
