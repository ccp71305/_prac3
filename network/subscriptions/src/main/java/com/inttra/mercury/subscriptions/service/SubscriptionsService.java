package com.inttra.mercury.subscriptions.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.database.DatabaseUtils;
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
import com.inttra.mercury.subscriptions.model.SubscriptionSearchAttributes;
import com.inttra.mercury.subscriptions.persistence.CustomizationConfigurationDao;
import com.inttra.mercury.subscriptions.persistence.SubscriptionsDao;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.subscriptions.model.Subscription.*;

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
     * To get list of Subscription based on search criteria.
     *
     * @param searchAttribute
     * @return List of Subscription
     * */
    public List<Subscription> searchSubscriptions(SubscriptionSearchAttributes searchAttribute) {
        /*
        * 1. get inttra company ids for child companies or ids of companies belong to global Id.
        * 2. set isSubmoduleRequired flag true if inttraCompanyId or globalId param present.
        * 3. prepare select query statement based on search attribute with value.
        * 4. get subscription list using select statement.
        * 5. sort result subscriptions based on sort field and sort order.
        * 6. paginate result.
        * 7. Add submodule entitlement as readonly configuration only if search by company id or global id.
        * */
        boolean isSubmoduleRequired = false;
        if (searchAttribute.getInttraCompanyId() != null && searchAttribute.getIsChildIncluded()) {
            searchAttribute.setInttraCompanyIds(networkParticipantService.getChildrenNetworkParticipantIds(searchAttribute.getInttraCompanyId())
                    .stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(",")));
            isSubmoduleRequired = true;
        } else if (searchAttribute.getGlobalId() != null) {
            NetworkParticipantSearchAttributes search = NetworkParticipantSearchAttributes.builder()
                                                            .globalId(String.valueOf(searchAttribute.getGlobalId()))
                                                            .build();
            searchAttribute.setInttraCompanyIds(networkParticipantService.searchNetworkParticipant(search)
                                                .stream()
                                                .map(NetworkParticipant::getInttraCompanyId)
                                                .map(String::valueOf)
                                                .collect(Collectors.joining(",")));
            isSubmoduleRequired = true;
        }
        String selectStatement = prepareSelectQueryStatement(searchAttribute);
        List<Subscription> results = subscriptionsDao.searchSubscriptions(selectStatement);

        results = sortSubscription(results, searchAttribute);

        List<Subscription> paginatedResults = DatabaseUtils.paginate(results, searchAttribute.getOffset(), searchAttribute.getLimit());

        // Add submodule entitlement as readonly configuration only if search by company id
        return isSubmoduleRequired ? addSubmoduleEntitlementConfiguration(paginatedResults, searchAttribute.getModule()) : paginatedResults;
    }


    /**
     * To prepare select query based on subscription search criteria.
     *
     * @param searchAttribute
     * @return List of Subscription
     * */
    private String prepareSelectQueryStatement(SubscriptionSearchAttributes searchAttribute) {

        String searchStatement = "Select * from " + subscriptionsDao.getOverriddenTableName() + ".";

        if (searchAttribute.getInttraCompanyId() != null && searchAttribute.getInttraCompanyId() > 0) {
            searchStatement = searchStatement + SUBSCRIPTION_MODULE_COMPANY_ID_INDEX
                    + " where inttraCompanyId in [ " + searchAttribute.getInttraCompanyId();
            if (searchAttribute.getIsChildIncluded() && !Strings.isNullOrEmpty(searchAttribute.getInttraCompanyIds())) {
                searchStatement = searchStatement + ", " + searchAttribute.getInttraCompanyIds();
            }
            searchStatement = searchStatement + " ]";

        } else if (searchAttribute.getGlobalId() != null && searchAttribute.getGlobalId() > 0) {
            searchStatement = searchStatement + SUBSCRIPTION_MODULE_COMPANY_ID_INDEX
                    + " where inttraCompanyId in [ " + searchAttribute.getGlobalId();
            if (!Strings.isNullOrEmpty(searchAttribute.getInttraCompanyIds())) {
                searchStatement = searchStatement + ", " + searchAttribute.getInttraCompanyIds();
            }
            searchStatement = searchStatement + " ]";

        } else if (!Strings.isNullOrEmpty(searchAttribute.getEdiId())) {
            searchStatement = searchStatement + SUBSCRIPTION_MODULE_EDI_ID_INDEX;
            searchStatement = searchStatement + " where ediId = " + searchAttribute.getEdiId();
        } else if (!Strings.isNullOrEmpty(searchAttribute.getFtpId())) {
            searchStatement = searchStatement + SUBSCRIPTION_MODULE_FTP_ID_INDEX;
            searchStatement = searchStatement + " where ftpId = " + searchAttribute.getFtpId();
        }

        if (searchAttribute.getModule() != null && !Strings.isNullOrEmpty(searchAttribute.getModule().name())) {
            searchStatement = searchStatement + " and moduleType = '" + searchAttribute.getModule().name() + "'";
        }

        System.out.println("searchStatement  " + searchStatement);
        return searchStatement;
    }


    /**
     * To sort subscription list based on sort field. Default sort field is subscription name.
     *
     * @param subscriptions
     * @param searchAttribute
     * @return List of Subscription
     * */
    private List<Subscription> sortSubscription(List<Subscription> subscriptions, SubscriptionSearchAttributes searchAttribute) {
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
                subscriptionComparator = Comparator.comparing(Subscription::getName, String.CASE_INSENSITIVE_ORDER);
                break;

            case SUBSCRIPTION_SORT_BY_MODULETYPE:
                subscriptionComparator = Comparator.comparing(Subscription::getName, String.CASE_INSENSITIVE_ORDER);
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

    /**
     * To Add submodule entitlement as readonly configuration.
     *
     * @param subscriptionList
     * @param module
     * @return List of Subscription
     * */
    private List<Subscription> addSubmoduleEntitlementConfiguration(List<Subscription> subscriptionList, ModuleType module) {
        subscriptionList.forEach(subscription -> {
            Optional<NetworkParticipant> networkParticipant = networkParticipantService.getNetworkParticipantByINTTRACompanyId(subscription.getInttraCompanyId());
            if(networkParticipant.isPresent()) {
                List<ModuleType> modules = (module == null) ? ModuleType.getModulesWithSubscriptions() : new ArrayList<>(Collections.singleton(module));
                modules.forEach(moduleType -> {
                    Map<String, String> subModuleEntitlements = networkParticipantService.getSubModuleEntitlements(com.inttra.mercury.networkparticipant.model.ModuleType.valueOf(moduleType.name()), networkParticipant.get().getId());
                    if (subscription.getModuleType().equals(moduleType)) {
                        subscription.setReadOnlyConfigurations(subModuleEntitlements);
                    }
                });
            }
        });
        return subscriptionList;
    }
}
