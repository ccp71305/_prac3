package com.inttra.mercury.subscriptions.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKeyImpl;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.subscriptions.model.Action;
import com.inttra.mercury.subscriptions.model.Audit;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.Customization;
import com.inttra.mercury.subscriptions.model.CustomizationConfiguration;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.persistence.CustomizationConfigurationDao;
import com.inttra.mercury.subscriptions.persistence.SubscriptionsDao;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Collections;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.stream.Collectors;

public class SubscriptionsService {

    private static final String CUSTOMIZATIONS_NOT_AVAILABLE = " customization(s) not available";

    private SubscriptionsDao subscriptionsDao;
    private CustomizationConfigurationDao customizationConfigurationdao;
    private NetworkParticipantReadService networkParticipantService;

    @Inject
    public SubscriptionsService(SubscriptionsDao subscriptionsDao,
                                CustomizationConfigurationDao customizationConfigurationDAO,
                                NetworkParticipantReadService networkParticipantService) {
        this.subscriptionsDao = subscriptionsDao;
        this.customizationConfigurationdao = customizationConfigurationDAO;
        this.networkParticipantService = networkParticipantService;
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
        List<Subscription> subscriptionList = subscriptionsDao.findByModuleAndCompanyId(moduleType, inttraCompanyId, includeInActive);
        Optional<NetworkParticipant> networkParticipant = networkParticipantService.getNetworkParticipantByINTTRACompanyId(inttraCompanyId);
        if(networkParticipant.isPresent()) {

            // Add submodule entitlement as readonly configuration
            Map<String, String> subModuleEntitlements = networkParticipantService.getSubModuleEntitlements(com.inttra.mercury.networkparticipant.model.ModuleType.valueOf(moduleType.name()), networkParticipant.get().getId());
            subscriptionList.forEach(subscription -> {
                subscription.setReadOnlyConfigurations(subModuleEntitlements);
            });
        }
        return subscriptionList;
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

        if (Objects.nonNull(subscription.getCustomizations()) && !subscription.getCustomizations().isEmpty()) {
            List<CustomizationConfiguration> customizationConfigurationList =
                    customizationConfigurationdao.findCustomizations(subscription.getSubscriptionIdentifier().name(),
                            subscription.getModuleType().name(),
                            Strings.nullToEmpty(subscription.getFirstContextCode()));

            List<String> inValidCustomizationList = subscription.getCustomizations().stream()
                                                    .filter(Objects::nonNull)
                                                    .filter(customization -> !validCustomization(customization, customizationConfigurationList))
                                                    .map(Customization::getName)
                                                    .collect(Collectors.toList());

            if (!inValidCustomizationList.isEmpty()) {
                throw new IllegalArgumentException(inValidCustomizationList.stream().collect(Collectors.joining(","))
                                                          + CUSTOMIZATIONS_NOT_AVAILABLE);
            }
        }

        validateWatermillActions(subscription);

    }

    private void validateWatermillActions(Subscription subscription) throws IllegalArgumentException {
        int watermillAperakActionOccurrence = subscription.getAperakWatermillActions().size();
        int watermillEdiActionOccurrence = subscription.getWatermillActions().size();

        if(watermillAperakActionOccurrence != 0) {
            if (watermillAperakActionOccurrence > 1) {
                throw new IllegalArgumentException("More than one aperak watermill action is not allowed.");
            }else{
                validateActionParameter(subscription.getAperakWatermillActions());
            }
        }

        if(watermillEdiActionOccurrence != 0) {
            if (watermillEdiActionOccurrence > 1) {
                throw new IllegalArgumentException("More than one edi watermill action is not allowed.");
            }else{
                validateActionParameter(subscription.getWatermillActions());
            }
        }

    }

    private boolean validCustomization(Customization customizationToValidate, List<CustomizationConfiguration> acceptedCustomizationConfigurations) {
        if(acceptedCustomizationConfigurations == null || acceptedCustomizationConfigurations.isEmpty()) {
            return false;
        }
        return acceptedCustomizationConfigurations.stream()
                .filter(Objects::nonNull)
                .anyMatch(customizationConfiguration -> customizationConfiguration.getName().equalsIgnoreCase(customizationToValidate.getName()));
    }

    private boolean isInvalidEmail(String emailString) {
        return Strings.isNullOrEmpty(emailString) || (emailString.chars().filter(ch -> ch == '@').count() != 1);
    }


    public List<CustomizationConfiguration> findCustomizations(String subscriptionIdentifier, String module, String context) {
        return customizationConfigurationdao.findCustomizations(subscriptionIdentifier, module, context);
    }

    public void validateActionParameter(List<Action> actions){

        if(actions != null) {
            actions.stream()
                    .forEach(action -> {
                        if (action.getActionParameters() == null) {
                            throw new IllegalArgumentException("Action Parameters are mandatory for watermill actions");
                        } else {
                            action.getActionParameters().stream()
                                    .forEach(actParam -> {
                                        if (actParam.getActionParameterType() == null
                                                || StringUtils.isBlank(actParam.getName())
                                                || StringUtils.isBlank(actParam.getValue())) {
                                            throw new IllegalArgumentException("Action Parameter Type,Name and Value are mandatory for watermill actions");
                                        }else if(!actParam.getName().equals("formats")){
                                            throw new IllegalArgumentException("Invalid action parameter name");
                                        }
                                    });
                        }
                    });
        }

    }

    /**
     * To get list of Subscription based on search param.
     *
     * @param module
     * @param inttraCompanyId
     * @param isChildIncluded
     * @param globalId
     * @param ftpId
     * @param ediId
     * @return List of Subscription
     * */
    public List<Subscription> findSubscriptions(String module, Integer inttraCompanyId, Boolean isChildIncluded,
                                                Integer globalId, String ftpId, String ediId) {

        /*
        * 1. call method based on Subscription group like company id, global id, edi id, ftp id.
        * 2. if all subscription group value not available than throw bad request exception.
        * */

        if (null != inttraCompanyId) {
            return findSubscriptionsByCompanyId(module, inttraCompanyId, isChildIncluded);
        } else if (null != globalId) {
            return findSubscriptionsByGlobalId(module, globalId);
        } else if (null != ediId) {
            return findSubscriptionsByEDIId(module, ediId);
        } else if (null != inttraCompanyId) {
            return findSubscriptionsByFTPId(module, ftpId);
        }
        return null;
    }

    /**
     * To get list of Subscription for inttra company and its child company if needed.
     *
     * @param module
     * @param inttraCompanyId
     * @param isChildIncluded
     * @return List of Subscription
     * */
    private List<Subscription> findSubscriptionsByCompanyId(String module, Integer inttraCompanyId, Boolean isChildIncluded) {

        /*
        * 1. if child company included == true
        *    --> call getChildrenNetworkParticipantIds method from NetworkParticipantReadService and get all child compay id
        *    --> prepare list of inttra company ids (company and its all child company ids)
        * 2. get related subscription for each company id from list.
        * */

        List<Subscription> subscriptionList = new ArrayList<>();
        List<Integer> inttraCompanyIds = new ArrayList<>();
        inttraCompanyIds.add(inttraCompanyId);

        if (null != isChildIncluded && isChildIncluded) {
            inttraCompanyIds.addAll(networkParticipantService.getChildrenNetworkParticipantIds(inttraCompanyId));
        }

        inttraCompanyIds.stream().distinct().forEach(id -> subscriptionList.addAll(findSubscriptionsByCompanyId(module, id)));
        return subscriptionList;
    }


    /**
     * To get list of Subscription for inttra company.
     *
     * @param module
     * @param inttraCompanyId
     * @return List of Subscription
     * */
    private List<Subscription> findSubscriptionsByCompanyId(String module, Integer inttraCompanyId) {
        /*
         * 1. if module is empty means we need to get all module subscription.
         * 2. for each module we are calling findByCompanyIdAndModule from SubscriptionsDao
         * */

        /*
            Please read.
            Why we are calling one by one module? why not adding one more index only with inttraCompanyId?
                There is already existing index with module and inttraCompanyId, also having 3 more other index.
                We don't want to add more index and increase load and cost of accessing aws dynamo db indexes.
        */

        List<ModuleType> modules = Strings.isNullOrEmpty(module) ? ModuleType.getAllModuleType()
                : new ArrayList<>(Collections.singleton(ModuleType.fromCode(module)));
        List<Subscription> subscriptionList = new ArrayList<>();
        modules.stream().forEach(moduleType -> subscriptionList.addAll(subscriptionsDao.findByCompanyIdAndModule(moduleType, inttraCompanyId)));

        // Add submodule entitlement as readonly configuration
        return addSubmoduleEntitlementConfiguration(subscriptionList, inttraCompanyId, modules);
    }

    /**
     * To Add submodule entitlement as readonly configuration.
     *
     * @param subscriptionList
     * @param inttraCompanyId
     * @param modules
     * @return List of Subscription
     * */
    private List<Subscription> addSubmoduleEntitlementConfiguration(List<Subscription> subscriptionList, Integer inttraCompanyId, List<ModuleType>  modules) {
        Optional<NetworkParticipant> networkParticipant = networkParticipantService.getNetworkParticipantByINTTRACompanyId(inttraCompanyId);
        if(networkParticipant.isPresent()) {
            modules.stream().forEach(moduleType -> {
                Map<String, String> subModuleEntitlements = networkParticipantService.getSubModuleEntitlements(com.inttra.mercury.networkparticipant.model.ModuleType.valueOf(moduleType.name()), networkParticipant.get().getId());
                subscriptionList.forEach(subscription -> {
                    subscription.setReadOnlyConfigurations(subModuleEntitlements);
                });
            });
        }
        return subscriptionList;
    }

    /**
     * To get list of Subscription for global company id.
     *
     * @param module
     * @param globalId
     * @return List of Subscription
     * */
    private List<Subscription> findSubscriptionsByGlobalId(String module, Integer globalId) {
        /*
         * 1. call existing searchNetworkParticipant method from NetworkParticipantReadService
         *    --> prepare list of inttra company ids of company belong to global company.
         * 2. get related subscription for each company id from list.
         * */
        List<Subscription> subscriptionList = new ArrayList<>();
        NetworkParticipantSearchAttributes search = NetworkParticipantSearchAttributes.builder().globalId(String.valueOf(globalId)).build();
        networkParticipantService.searchNetworkParticipant(search).stream()
                .forEach(np -> subscriptionList.addAll(findSubscriptionsByCompanyId(module, np.getInttraCompanyId())));

        return subscriptionList;
    }

    /**
     * To get list of Subscription for EDI id.
     *
     * @param module
     * @param ediId
     * @return List of Subscription
     * */
    private List<Subscription> findSubscriptionsByEDIId(String module, String ediId) {
        /*
         * 1. call findByEDIId from SubscriptionsDao
         * 2. if module is given than filter with given module
         * */
        /*
            Why we are filtering with module? why not adding one more index only with edi id and module type?
                There is already existing index with ediId, also having 3 more other index.
                We don't want to add more index and increase load and cost of accessing aws dynamo db indexes.
        */
        List<Subscription> subscriptionList = subscriptionsDao.findByEDIId(ediId);
        return (!Strings.isNullOrEmpty(module)) ? filterWithModule(module, subscriptionList): subscriptionList;
    }

    /**
     * To get list of Subscription for EDI id.
     *
     * @param module
     * @param ftpId
     * @return List of Subscription
     * */
    private List<Subscription> findSubscriptionsByFTPId(String module, String ftpId) {
        /*
         * 1. call findByFTPId from SubscriptionsDao
         * 2. if module is given than filter with given module
         * */
        /*
            Why we are filtering with module? why not adding one more index only with ftp id and module type?
                There is already existing index with ftpId, also having 3 more other index.
                We don't want to add more index and increase load and cost of accessing aws dynamo db indexes.
        */
        List<Subscription> subscriptionList = subscriptionsDao.findByFTPId(ftpId);
        return (!Strings.isNullOrEmpty(module)) ? filterWithModule(module, subscriptionList): subscriptionList;
    }

    private List<Subscription> filterWithModule(String module, List<Subscription> subscriptionList) {
        ModuleType moduleType = ModuleType.fromCode(module);
        subscriptionList.stream()
                .filter(s -> s.getModuleType().equals(moduleType))
                .collect(Collectors.toList());
        return subscriptionList;
    }
}
