package com.inttra.mercury.subscriptions.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKeyImpl;
import com.inttra.mercury.security.Encryptor;
import com.inttra.mercury.subscriptions.config.SubscriptionConfig;
import com.inttra.mercury.subscriptions.model.Audit;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.persistence.SubscriptionsDao;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.NotFoundException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class SubscriptionsService {

    private final ParameterStoreLookup parameterStoreLookup;
    private final Encryptor encryptor;
    private SubscriptionsDao subscriptionsDao;

    @Inject
    public SubscriptionsService(SubscriptionsDao subscriptionsDao,
                                SubscriptionConfig subscriptionConfig,
                                ParameterStoreLookup parameterStoreLookup) {
        this.subscriptionsDao = subscriptionsDao;
        this.parameterStoreLookup = parameterStoreLookup;
        this.encryptor = createEncryptor(subscriptionConfig);
    }

    public Subscription inSecureCreateOrUpdate(InttraPrincipal actor, Subscription subscription) {
        // if hash key not provided, assume new. If new, then remove secure action parameters
        // if hash key is provided and subscription not found, then assume new. If new, then remove secure action parameters
        // if existing subscription found, then replace new secure action parameters with existing secure action parameters
        if (Strings.isNullOrEmpty(subscription.getHashKey())) {
            removeSecure(subscription);
        } else {
            Subscription existingSubscription = findByHashKey(subscription.getHashKey()).orElse(null);
            if (existingSubscription == null) {
                removeSecure(subscription);
            } else {
                replaceSecure(subscription, existingSubscription);
            }
        }
        return createOrUpdate(actor, subscription);
    }

    public List<Subscription> findSubscription(Integer inttraCompanyId, ModuleType moduleType, boolean includeInActive) {
        return removeSecure(subscriptionsDao.findByModuleAndCompanyId(moduleType, inttraCompanyId, includeInActive));
    }

    public void deleteSubscriptionById(String hashKey)
        throws DBRecordNotFoundException {

        final Subscription subscription = Subscription.builder()
            .hashKey(hashKey)
            .build();
        subscriptionsDao.deleteById(subscription);
    }

    public List<Subscription> findAllSubscriptions(ModuleType moduleType) {
        return removeSecure(subscriptionsDao.findAll(moduleType));
    }

    public List<Subscription> findAllSubscriptions(List<Integer> inttraCompanyIds, ModuleType moduleType, ContextCode contextCode) {
        List<DynamoHashKey<String>> subscriptionIds = inttraCompanyIds
            .stream()
            .map(id -> Subscription.builder()
                .inttraCompanyId(id)
                .moduleType(moduleType)
                .contextCode(contextCode)
                .build()
            )
            .distinct()
            .collect(Collectors.toList());
        return removeSecure(subscriptionsDao.findAll(subscriptionIds));
    }

    public Optional<Subscription> findByHashKey(String hashKey) {
        Optional<Subscription> optionalSubscription = subscriptionsDao.findOne(new DynamoHashKeyImpl<String>(hashKey));
        return optionalSubscription.map(this::removeSecure);
    }

    public Subscription updateActiveFlag(InttraPrincipal actor, String hashKey, boolean activeFlag) throws DBRecordNotFoundException {
        Optional<Subscription> subscription = findByHashKey(hashKey);
        if(subscription.isEmpty()) {
            throw new DBRecordNotFoundException(String.format("No subscription found for hashkey %s:", hashKey));
        }
        Subscription subscriptionToUpdate = subscription.get();
        if(subscriptionToUpdate.getAudit() == null) {
            subscriptionToUpdate.setAudit(new Audit(actor));
        } else {
            subscriptionToUpdate.getAudit().updateLastModified(actor);
        }
        subscriptionToUpdate.setActiveFlag(activeFlag);
        return subscriptionsDao.save(subscriptionToUpdate);
    }

    private Encryptor createEncryptor(SubscriptionConfig subscriptionConfig) {
        String password = parameterStoreLookup.lookup(subscriptionConfig.getPasswordKey());
        String salt = parameterStoreLookup.lookup(subscriptionConfig.getSaltKey());
        return new Encryptor(password, salt);
    }

    private List<Subscription> removeSecure(List<Subscription> subscriptions) {
        if (subscriptions != null) {
            subscriptions.forEach(this::removeSecure);
        }
        return subscriptions;
    }

    private Subscription removeSecure(Subscription subscription) {
        if (subscription.getActions() != null) {
            subscription.getActions().removeIf(action -> action.getSecure() != null && action.getSecure());
        }
        return subscription;
    }

    private void replaceSecure(Subscription subscription, Subscription existingSubscription) {
        removeSecure(subscription);
        if (existingSubscription.getActions() != null) {
            existingSubscription.getActions().forEach(action -> {
                if (action.getSecure() != null && action.getSecure()) {
                    subscription.getActions().add(action);
                }
            });
        }
    }

    public Subscription secureCreateOrUpdate(InttraPrincipal actor, Subscription subscription) {
        if (subscription.getActions() != null) {
            subscription.getActions().forEach(action -> {
                if (action.getSecure() != null && action.getSecure() && action.getActionParameters() != null) {
                    action.getActionParameters().forEach(actionParameter -> {
                        actionParameter.setValue(encryptor.encrypt(actionParameter.getValue()) );
                    });
                }
            });
        }
        return createOrUpdate(actor, subscription);
    }

    private Subscription createOrUpdate(InttraPrincipal actor, Subscription subscription) {
        if(subscription.getAudit() == null) {
            subscription.setAudit(new Audit(actor));
        }
        else {
            subscription.getAudit().updateLastModified(actor);
        }
        return subscriptionsDao.save(subscription);
    }


    public Subscription secureGet(String hashKey) {
        Optional<Subscription> optionalSubscription = subscriptionsDao.findOne(new DynamoHashKeyImpl<String>(hashKey));
        if (optionalSubscription.isEmpty()) {
            throw new NotFoundException(hashKey);
        }
        Subscription subscription = optionalSubscription.get();
        if (subscription.getActions() != null) {
            subscription.getActions().forEach(action -> {
                if (action.getSecure() != null && action.getSecure() && action.getActionParameters() != null) {
                    action.getActionParameters().forEach(actionParameter -> {
                        actionParameter.setValue(encryptor.decrypt(actionParameter.getValue()) );
                    });
                }
            });
        }
        return subscription;
    }
}
