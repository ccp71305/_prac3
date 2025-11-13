package com.inttra.mercury.subscriptions.persistence;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.security.Encryptor;
import com.inttra.mercury.subscriptions.config.SubscriptionConfig;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.SubscriptionSearchAttributes;
import com.inttra.mercury.subscriptions.model.Subscriptions;
import lombok.extern.slf4j.Slf4j;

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
public class SubscriptionsDao {

    private final DatabaseRepository<Subscription, DefaultPartitionKey<String>> repository;
    private final ParameterStoreLookup parameterStoreLookup;
    private final Encryptor encryptor;

    @Inject
    public SubscriptionsDao(DatabaseRepository<Subscription, DefaultPartitionKey<String>> repository,
                            SubscriptionConfig subscriptionConfig,
                            ParameterStoreLookup parameterStoreLookup) {
        if (repository == null) {
            throw new IllegalArgumentException("repository must not be null");
        }
        if (subscriptionConfig == null) {
            throw new IllegalArgumentException("subscriptionConfig must not be null");
        }
        if (parameterStoreLookup == null) {
            throw new IllegalArgumentException("parameterStoreLookup must not be null");
        }
        
        this.repository = repository;
        this.parameterStoreLookup = parameterStoreLookup;
        this.encryptor = createEncryptor(subscriptionConfig);
    }

    public Subscription save(Subscription entity) {
        Subscription encryptedSubscription = encryptSubscription(entity);
        return decryptSubscription(repository.save(encryptedSubscription));
    }

    public List<Subscription> findAll(ModuleType moduleType) {
        if (moduleType == null) {
            throw new IllegalArgumentException("moduleType must not be null");
        }
        
        // Key condition alone is enough;
        QuerySpec querySpec = DefaultQuerySpec.builder()
            .indexName(SUBSCRIPTION_MODULE_INDEX)
            .partitionKeyName("moduleType")
            .partitionKeyValue(CloudAttributeValue.ofString(moduleType.name()))
            .build();
            
        List<Subscription> subscriptions = repository.query(querySpec);
        return subscriptions.stream()
                .map(s -> findById(s.getHashKey()).orElse(null))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public Optional<Subscription> findById(String hashKey) {
        if (hashKey == null) {
            throw new IllegalArgumentException("hashKey must not be null");
        }
        return repository.findById(new DefaultPartitionKey<>(hashKey))
                .map(this::decryptSubscription);
    }

    /**
     * Deletes a subscription by its hash key.
     *
     * @param hashKey the hash key to delete
     */
    public void deleteByHashKey(String hashKey) {
        if (hashKey == null) {
            throw new IllegalArgumentException("hashKey must not be null");
        }
        repository.deleteById(new DefaultPartitionKey<>(hashKey));
    }

    public List<Subscription> findAll(List<Subscription> subscriptions) {
        if (subscriptions == null) {
            return List.of();
        }
        List<DefaultPartitionKey<String>> repoKeys = subscriptions.stream()
                .filter(Objects::nonNull)
                .map(Subscription::getHashKey)
                .filter(Objects::nonNull)
                .map(DefaultPartitionKey::new)
                .collect(Collectors.toList());

        if (repoKeys.isEmpty()) {
            return List.of();
        }

        return repository.findAll(repoKeys).stream()
                .map(this::decryptSubscription)
                .filter(Objects::nonNull)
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

        List<Subscription> subscriptionListFromGSI = executeSearch(searchAttribute);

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

    public List<Subscription> getSubscriptionExportHashValues(SubscriptionSearchAttributes searchAttribute) {
        return executeSearch(searchAttribute);
    }


    public Subscriptions getSubscriptionDetailsForExport(List<Subscription> result, SubscriptionSearchAttributes searchAttribute) {
        List<Subscription> results = findAll(result.stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList()));
        return Subscriptions.builder().total(results.size()).batchSize(results.size()).results(results).offSet(searchAttribute.getOffset()).build();
    }

    /**
     * Execute search using cloud-sdk QuerySpec instead of PartiQL.
     * This method handles complex search criteria by executing multiple queries and merging results.
     */
    private List<Subscription> executeSearch(SubscriptionSearchAttributes searchAttribute) {
        // Search by company IDs (including related companies)
        if (searchAttribute.getInttraCompanyId() != null && searchAttribute.getInttraCompanyId() > 0) {
            List<Integer> companyIds = new java.util.ArrayList<>();
            companyIds.add(searchAttribute.getInttraCompanyId());
            
            if (Boolean.TRUE.equals(searchAttribute.getIsChildIncluded()) && searchAttribute.getRelatedCompanyIds() != null) {
                companyIds.addAll(searchAttribute.getRelatedCompanyIds());
            }
            
            return searchByCompanyIds(companyIds, searchAttribute.getModule());
            
        } else if (searchAttribute.getGlobalId() != null && searchAttribute.getGlobalId() > 0) {
            List<Integer> companyIds = new java.util.ArrayList<>();
            companyIds.add(searchAttribute.getGlobalId());
            
            if (Boolean.TRUE.equals(searchAttribute.getIsChildIncluded()) && searchAttribute.getRelatedCompanyIds() != null) {
                companyIds.addAll(searchAttribute.getRelatedCompanyIds());
            }
            
            return searchByCompanyIds(companyIds, searchAttribute.getModule());
            
        } else if (!Strings.isNullOrEmpty(searchAttribute.getEdiId())) {
            return searchByEdiId(searchAttribute.getEdiId(), searchAttribute.getModule());
            
        } else if (!Strings.isNullOrEmpty(searchAttribute.getFtpId())) {
            return searchByFtpId(searchAttribute.getFtpId(), searchAttribute.getModule());
        }
        
        return List.of();
    }

    /**
     * Search subscriptions by multiple company IDs using cloud-sdk queries.
     * Executes one query per company ID and merges results.
     */
    private List<Subscription> searchByCompanyIds(List<Integer> companyIds, ModuleType moduleType) {
        return companyIds.stream()
                .distinct()
                .flatMap(companyId -> {
                    DefaultQuerySpec.Builder queryBuilder = DefaultQuerySpec.builder()
                            .indexName(SUBSCRIPTION_MODULE_COMPANY_ID_INDEX)
                            .partitionKeyName("inttraCompanyId")
                            .partitionKeyValue(CloudAttributeValue.ofNumber(companyId));
                    
                    if (moduleType != null) {
                        queryBuilder.sortKeyName("moduleType")
                                .sortKeyValue(CloudAttributeValue.ofString(moduleType.name()));
                    }
                    
                    List<Subscription> results = repository.query(queryBuilder.build());
                    return results.stream();
                })
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * Search subscriptions by EDI ID using cloud-sdk query.
     */
    private List<Subscription> searchByEdiId(String ediId, ModuleType moduleType) {
    QuerySpec querySpec = DefaultQuerySpec.builder()
        .indexName(SUBSCRIPTION_MODULE_EDI_ID_INDEX)
        .partitionKeyName("ediId")
        .partitionKeyValue(CloudAttributeValue.ofString(ediId))
        .build();
        
        List<Subscription> results = repository.query(querySpec);
        
        if (moduleType != null) {
            return results.stream()
                    .filter(s -> moduleType.equals(s.getModuleType()))
                    .collect(Collectors.toList());
        }
        
        return results;
    }

    /**
     * Search subscriptions by FTP ID using cloud-sdk query.
     */
    private List<Subscription> searchByFtpId(String ftpId, ModuleType moduleType) {
    QuerySpec querySpec = DefaultQuerySpec.builder()
        .indexName(SUBSCRIPTION_MODULE_FTP_ID_INDEX)
        .partitionKeyName("ftpId")
        .partitionKeyValue(CloudAttributeValue.ofString(ftpId))
        .build();
        
        List<Subscription> results = repository.query(querySpec);
        
        if (moduleType != null) {
            return results.stream()
                    .filter(s -> moduleType.equals(s.getModuleType()))
                    .collect(Collectors.toList());
        }
        
        return results;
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
        if (moduleType == null) {
            throw new IllegalArgumentException("moduleType must not be null");
        }
        
        QuerySpec querySpec = DefaultQuerySpec.builder()
            .indexName(SUBSCRIPTION_MODULE_COMPANY_ID_INDEX)
            .partitionKeyName("inttraCompanyId")
            .partitionKeyValue(CloudAttributeValue.ofNumber(companyId))
            .sortKeyName("moduleType")
            .sortKeyValue(CloudAttributeValue.ofString(moduleType.name()))
            .build();

        List<Subscription> subscriptions = repository.query(querySpec);

        if (includeInActive) {
            return subscriptions.stream()
                    .map(s -> findById(s.getHashKey()).orElse(null))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        return subscriptions.stream()
                .map(s -> findById(s.getHashKey()).orElse(null))
                .filter(s -> s != null && s.getActiveFlag())
                .collect(Collectors.toList());
    }

    public List<Subscription> findByEdiId(ModuleType moduleType, String ediId, boolean includeInActive) {
        if (moduleType == null) {
            throw new IllegalArgumentException("moduleType must not be null");
        }
        if (ediId == null) {
            throw new IllegalArgumentException("ediId must not be null");
        }
        
        QuerySpec querySpec = DefaultQuerySpec.builder()
            .indexName(Subscription.SUBSCRIPTION_MODULE_EDI_ID_INDEX)
            .partitionKeyName("ediId")
            .partitionKeyValue(CloudAttributeValue.ofString(ediId))
            .build();

        List<Subscription> subscriptions = repository.query(querySpec);

        if (includeInActive) {
            return subscriptions.stream()
                    .map(s -> findById(s.getHashKey()).orElse(null))
                    .filter(s -> s != null && s.getModuleType().equals(moduleType))
                    .collect(Collectors.toList());
        }
        return subscriptions.stream()
                .map(s -> findById(s.getHashKey()).orElse(null))
                .filter(s -> s != null && s.getActiveFlag() && s.getModuleType().equals(moduleType))
                .collect(Collectors.toList());
    }

    public List<Subscription> findByFtpId(ModuleType moduleType, String ftpId, boolean includeInActive) {
        if (moduleType == null) {
            throw new IllegalArgumentException("moduleType must not be null");
        }
        if (ftpId == null) {
            throw new IllegalArgumentException("ftpId must not be null");
        }
        
        QuerySpec querySpec = DefaultQuerySpec.builder()
            .indexName(Subscription.SUBSCRIPTION_MODULE_FTP_ID_INDEX)
            .partitionKeyName("ftpId")
            .partitionKeyValue(CloudAttributeValue.ofString(ftpId))
            .build();

        List<Subscription> subscriptions = repository.query(querySpec);

        if (includeInActive) {
            return subscriptions.stream()
                    .map(s -> findById(s.getHashKey()).orElse(null))
                    .filter(s -> s != null && s.getModuleType().equals(moduleType))
                    .collect(Collectors.toList());
        }
        return subscriptions.stream()
                .map(s -> findById(s.getHashKey()).orElse(null))
                .filter(s -> s != null && s.getActiveFlag() && s.getModuleType().equals(moduleType))
                .collect(Collectors.toList());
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
