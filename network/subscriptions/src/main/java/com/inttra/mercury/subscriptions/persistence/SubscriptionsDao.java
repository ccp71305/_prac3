package com.inttra.mercury.subscriptions.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.security.Encryptor;
import com.inttra.mercury.subscriptions.config.SubscriptionConfig;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public class SubscriptionsDao extends DynamoDBCrudRepository<Subscription, DynamoHashKey<String>> {

    private final ParameterStoreLookup parameterStoreLookup;
    private final Encryptor encryptor;

    @Inject
    public SubscriptionsDao(DynamoDBMapper dynamoDBMapper,
                            DynamoDBMapperConfig dynamoDBMapperConfig,
                            SubscriptionConfig subscriptionConfig,
                            ParameterStoreLookup parameterStoreLookup) {
        super(dynamoDBMapper,
            dynamoDBMapperConfig,
            DynamoRepositoryConfig
                .builder()
                .domainType(Subscription.class)
                .build()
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
        List<Subscription> subscriptions = query(Subscription.SUBSCRIPTION_MODULE_INDEX,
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

    public List<Subscription> findByModuleAndCompanyId(ModuleType moduleType, int companyId, boolean includeInActive) {
        List<Subscription> subscriptions = query(Subscription.SUBSCRIPTION_MODULE_COMPANY_ID_INDEX,
            new AttributeValue().withS(moduleType.name()), new AttributeValue().withN(String.valueOf(companyId)),
            "moduleType = :hashKeyValue and inttraCompanyId = :sortKeyValue");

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

    public List<Subscription> findByCompanyIdAndModule(ModuleType moduleType, Integer inttraCompanyId, Boolean includeInactive) {
        List<Subscription> subscriptions = query(Subscription.SUBSCRIPTION_MODULE_COMPANY_ID_INDEX,
                new AttributeValue().withN(String.valueOf(inttraCompanyId)), new AttributeValue().withS(moduleType.name()),
                "inttraCompanyId = :hashKeyValue and moduleType = :sortKeyValue");

        return decryptSubscriptionList(subscriptions, includeInactive);
    }

    public List<Subscription> findByCompanyId(Integer inttraCompanyId, Boolean includeInactive,
                                              String exclusiveStartKey, int limit) {
        List<Subscription> subscriptions = query(Subscription.SUBSCRIPTION_MODULE_COMPANY_ID_INDEX,
                String.valueOf(inttraCompanyId), null,
                "inttraCompanyId = :hashKeyValue", limit, exclusiveStartKey);

        return decryptSubscriptionList(subscriptions, includeInactive);
    }

    public List<Subscription> findByEDIId(String ediId, Boolean includeInactive) {
        List<Subscription> subscriptions = query(Subscription.SUBSCRIPTION_MODULE_EDI_ID_INDEX,
                new AttributeValue().withS(ediId), null,
                "ediId = :hashKeyValue");

        return decryptSubscriptionList(subscriptions, includeInactive);
    }

    public List<Subscription> findByEDIIdAndModule(String ediId, ModuleType moduleType, Boolean includeInactive) {
        List<Subscription> subscriptions = query(Subscription.SUBSCRIPTION_MODULE_EDI_ID_INDEX,
                new AttributeValue().withS(ediId), new AttributeValue().withS(moduleType.name()),
                "ediId = :hashKeyValue and moduleType = :sortKeyValue");

        return decryptSubscriptionList(subscriptions, includeInactive);
    }

    public List<Subscription> findByFTPId(String ftpId, Boolean includeInactive) {
        List<Subscription> subscriptions = query(Subscription.SUBSCRIPTION_MODULE_FTP_ID_INDEX,
                new AttributeValue().withS(ftpId), null,
                "ftpId = :hashKeyValue");

        return decryptSubscriptionList(subscriptions, includeInactive);
    }

    public List<Subscription> findByFTPIdAndModule(String ftpId, ModuleType moduleType, Boolean includeInactive) {
        List<Subscription> subscriptions = query(Subscription.SUBSCRIPTION_MODULE_FTP_ID_INDEX,
                new AttributeValue().withS(ftpId), new AttributeValue().withS(moduleType.name()),
                "ftpId = :hashKeyValue and moduleType = :sortKeyValue");

        return decryptSubscriptionList(subscriptions, includeInactive);
    }

    private List<Subscription> decryptSubscriptionList(List<Subscription> subscriptions, Boolean includeInactive) {
        if (includeInactive) {
            return subscriptions
                    .stream()
                    .map(s -> findOne(s).orElse(null))
                    .filter(s -> s != null)
                    .map(this::decryptSubscription)
                    .collect(Collectors.toList());
        }
        return subscriptions
                .stream()
                .map(s -> findOne(s).orElse(null))
                .filter(s -> s != null && s.getActiveFlag()) // get only Active Subscriptions.
                .map(this::decryptSubscription)
                .collect(Collectors.toList());
    }
}
