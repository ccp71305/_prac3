package com.inttra.mercury.subscriptions.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKeyImpl;
import com.inttra.mercury.subscriptions.model.Action;
import com.inttra.mercury.subscriptions.model.Audit;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.persistence.SubscriptionsDao;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class SubscriptionsService {

    private SubscriptionsDao subscriptionsDao;

    @Inject
    public SubscriptionsService(SubscriptionsDao subscriptionsDao) {
        this.subscriptionsDao = subscriptionsDao;
    }

    public Subscription createOrUpdate(InttraPrincipal actor, Subscription subscription) {
        validateSubscription(subscription);
        if(subscription.getAudit() == null) {
            subscription.setAudit(new Audit(actor));
        }
        else {
            subscription.getAudit().updateLastModified(actor);
        }
        return subscriptionsDao.save(subscription);
    }

    public List<Subscription> findSubscription(Integer inttraCompanyId, ModuleType moduleType, boolean includeInActive) {
        return subscriptionsDao.findByModuleAndCompanyId(moduleType, inttraCompanyId, includeInActive);
    }

    public List<Subscription> findSubscription(String ediId, ModuleType moduleType, boolean includeInActive) {
        return subscriptionsDao.findByEdiId(moduleType, ediId, includeInActive);
    }
    public List<Subscription> findSubscriptionbyFtpId(String ftpId, ModuleType moduleType, boolean includeInActive) {
        return subscriptionsDao.findByFtpId(moduleType, ftpId, includeInActive);
    }
    public void deleteSubscriptionById(String hashKey)
            throws DBRecordNotFoundException {

        final Subscription subscription = Subscription.builder()
                .hashKey(hashKey)
                .build();
        subscriptionsDao.deleteById(subscription);
    }

    public List<Subscription> findAllSubscriptions(ModuleType moduleType) {
        return subscriptionsDao.findAll(moduleType);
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
        return subscriptionsDao.findAll(subscriptionIds);
    }

    public Optional<Subscription> findByHashKey(String hashKey) {
        return subscriptionsDao.findOne(new DynamoHashKeyImpl<String>(hashKey));
    }

    public Subscription updateActiveFlag(InttraPrincipal actor, String hashKey, boolean activeFlag) throws DBRecordNotFoundException {
        Optional<Subscription> subscription = findByHashKey(hashKey);
        if(!subscription.isPresent()) {
            throw new DBRecordNotFoundException(String.format("No subscription found for hashkey %s:", hashKey));
        }
        else{
            Subscription subscriptionToUpdate = subscription.get();
            if(subscriptionToUpdate.getAudit() == null) {
                subscriptionToUpdate.setAudit(new Audit(actor));
            }
            else {
                subscriptionToUpdate.getAudit().updateLastModified(actor);
            }
            subscriptionToUpdate.setActiveFlag(activeFlag);
            return subscriptionsDao.save(subscriptionToUpdate);
        }
    }

    private void validateSubscription(Subscription subscription) {
        List<Action> emailBasedActions = new ArrayList<>();
        emailBasedActions.addAll(subscription.getEmailActions());
        emailBasedActions.addAll(subscription.getErrorEmailActions());
        if(emailBasedActions.stream().anyMatch(emailAction -> isInvalidEmail(emailAction.getRefId()))) {
            throw new IllegalArgumentException("Invalid email Address");
        }
    }

    private boolean isInvalidEmail(String emailString) {
        return Strings.isNullOrEmpty(emailString) || (emailString.chars().filter(ch -> ch == '@').count() != 1);
    }


}
