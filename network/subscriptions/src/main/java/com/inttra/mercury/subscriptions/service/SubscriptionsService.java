package com.inttra.mercury.subscriptions.service;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKeyImpl;
import com.inttra.mercury.excel.impl.ExcelWriter;
import com.inttra.mercury.excel.impl.ResultSheet;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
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
import com.inttra.mercury.subscriptions.model.Subscriptions;
import com.inttra.mercury.subscriptions.model.export.SubscriptionHelper;
import com.inttra.mercury.subscriptions.model.SubscriptionSearchAttributes;
import com.inttra.mercury.subscriptions.persistence.CustomizationConfigurationDao;
import com.inttra.mercury.subscriptions.persistence.SubscriptionsDao;
import com.inttra.mercury.util.JsonSupport;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.StreamingOutput;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class SubscriptionsService implements SubscriptionReadOnlyService {
    private static final String CUSTOMIZATIONS_NOT_AVAILABLE = " customization(s) not available";
    public static final int MAX_ITERATIONS_FOR_EXPORTS = 100;
    public static final int BATCH_SIZE_FOR_EXPORTS = 3000;
    private static final int BATCH_SIZE_FOR_SEARCH = 49;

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
            subscriptionList.forEach(subscription -> subscription.setReadOnlyConfigurations(subModuleEntitlements));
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
    public Subscriptions searchSubscriptions(SubscriptionSearchAttributes searchAttribute) {
        /*
        * 1. get inttra company ids for child companies or ids of companies belong to global Id.
        * 2. set isSubmoduleRequired flag true if inttraCompanyId or globalId param present.
        * 3. prepare select query statement based on search attribute with value.
        * 4. get subscription list using select statement.
        * 5. sort result subscriptions based on sort field and sort order.
        * 6. paginate result.
        * 7. Add submodule entitlement as readonly configuration only if search by company id or global id.
        * */
        boolean isSubmoduleRequired = (searchAttribute.getInttraCompanyId() != null || searchAttribute.getGlobalId() != null) ? true : false;
        assignRelatedCompanyIds(searchAttribute);
        /*
         * 1. if relatedCompanyIds are more than or equal to 50, We are getting Amazon DynamoDB Exception.
         * 2. To avoid that we are searching subscriptions based on batches.
         * 3. Batch size limit is 49.
         * 4. everytime at the end of each iteration we are setting the relatedCompanyIds list to original otherwise we may indexoutofbound exception.
         * 5. Searching based on ediId or ftpId we can directly get the result because no involvement of relatedCompanyIds concept.
         * */

        Subscriptions results = new Subscriptions();
        addBatchSubscriptions(results, searchAttribute);

        // Add submodule entitlement as readonly configuration only if search by company id
        return isSubmoduleRequired ? addSubmoduleEntitlementConfiguration(results, searchAttribute.getModule()) : results;
    }

    public void assignRelatedCompanyIds(SubscriptionSearchAttributes searchAttribute) {
        if (searchAttribute.getInttraCompanyId() != null && searchAttribute.getIsChildIncluded()) {
            Optional<NetworkParticipant> np = networkParticipantService.getNetworkParticipantByINTTRACompanyId(searchAttribute.getInttraCompanyId());
            if (np.isPresent()) {
                List<NetworkParticipant> childNps = networkParticipantService.getNetworkParticipantChildren(np.get().getId());
                searchAttribute.setRelatedCompanyIds(childNps.stream().map(NetworkParticipant::getInttraCompanyId).collect(Collectors.toList()));
            }
        } else if (searchAttribute.getGlobalId() != null) {
            NetworkParticipantSearchAttributes search = NetworkParticipantSearchAttributes.builder()
                    .globalId(String.valueOf(searchAttribute.getGlobalId()))
                    .build();
            searchAttribute.setRelatedCompanyIds(networkParticipantService.searchNetworkParticipant(search)
                    .stream()
                    .map(NetworkParticipant::getInttraCompanyId)
                    .collect(Collectors.toList()));
        }
    }


    /**
     * To Add submodule entitlement as readonly configuration.
     *
     * @param Subscriptions
     * @param module
     * @return List of Subscription
     * */
    private Subscriptions addSubmoduleEntitlementConfiguration(Subscriptions Subscriptions, ModuleType module) {
        Subscriptions.getResults().forEach(subscription -> {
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
        return Subscriptions;
    }

//    public StreamingOutput exportFile(SubscriptionSearchAttributes searchAttribute) {
//        /*
//         * 1. create excel writer
//         * 2. assign related company ids for child company and global company
//         * 3. set isSubmoduleRequired flag true if inttraCompanyId or globalId param present.
//         * 4. if module is null in SubscriptionSearchAttributes, get all module list
//         * 5. for each module create new sheet and write data
//         *      1. writing subscription data in worksheet in chunks.
//         *      2. if subscription result is empty, braking while loop - no more data to write in sheet.
//         *      3. if subscription result is not empty, creating result sheet and writing using excel writer.
//         *      4. assign next offset = current offset + result size.
//         *      5. new offset is more than total than breaking while loop - no more data to write in sheet.
//         * 6. call excelWriter.getWorkBookAsStreaming() to write workbook as streaming.
//         * */
//
//        //create excel writer
//        ExcelWriter excelWriter = new ExcelWriter();
//
//        assignRelatedCompanyIds(searchAttribute);
//
//        List<ModuleType> modules = (searchAttribute.getModule() == null) ? ModuleType.getModulesWithSubscriptions()
//                                                                : new ArrayList<>(Collections.singleton(searchAttribute.getModule()));
//        int emptySheet = 0;
//        for (ModuleType moduleType : modules) {
//            searchAttribute.setModule(moduleType);
//
//            // we are writing subscription data in worksheet in chunks
//            int counter = 0;        //counter for not iterate more than limit and avoid infinite iteration
//            searchAttribute.setOffset(0);
//            searchAttribute.setLimit(BATCH_SIZE_FOR_EXPORTS);
//
//            while (counter <= MAX_ITERATIONS_FOR_EXPORTS) {
//                counter++;
//                Subscriptions subscriptions = new Subscriptions();
//                addBatchSubscriptions(subscriptions, searchAttribute);
//                if (null == subscriptions.getResults() || subscriptions.getResults().isEmpty()) {
//                    if (counter == 1) {
//                        emptySheet++;
//                    }
//                    break;
//                } else {
//                    ResultSheet subscriptionBatchedResults = getSubscriptionResultSheet(moduleType, searchAttribute, subscriptions.getResults());
//                    excelWriter.writeToSheet(subscriptionBatchedResults);
//                    // assign next offset = current offset + result size
//                    searchAttribute.setOffset(searchAttribute.getOffset() + subscriptionBatchedResults.getResults().size());
//
//                    if (subscriptions.getTotal() <= searchAttribute.getOffset()) {
//                        break;
//                    }
//                }
//            }
//        }
//
//        if (emptySheet == modules.size()) {
//            throw new WebApplicationException("No records found to export.", Response.Status.BAD_REQUEST);
//        }
//
//        return excelWriter.getWorkBookAsStreaming();
//    }

    public Subscriptions addBatchSubscriptions(Subscriptions subscriptions, SubscriptionSearchAttributes searchAttribute) {
        subscriptions.setOffSet(searchAttribute.getOffset());
        //Everytime it enters if relatedCompanyIds are present.
        if(searchAttribute.getRelatedCompanyIds() != null && !searchAttribute.getRelatedCompanyIds().isEmpty()){
            for(List<Integer> batchRelatedCompanyIds : Lists.partition(searchAttribute.getRelatedCompanyIds(), BATCH_SIZE_FOR_SEARCH)) {
                SubscriptionSearchAttributes copyOfSubscriptionSearchAttributes = JsonSupport.deepCopy(searchAttribute);
                copyOfSubscriptionSearchAttributes.setRelatedCompanyIds(batchRelatedCompanyIds);
                Subscriptions batchSubscriptions = subscriptionsDao.searchSubscriptions(copyOfSubscriptionSearchAttributes);
                subscriptions.add(batchSubscriptions);
            }
        }
        else{
            subscriptions.add(subscriptionsDao.searchSubscriptions(searchAttribute));
            return subscriptions;
        }
        return subscriptions;
    }

    public Subscriptions addBatchSubscriptions(Subscriptions subscriptions, SubscriptionSearchAttributes searchAttribute, int counter) {
        subscriptions.setOffSet(searchAttribute.getOffset());
        //Everytime it enters if relatedCompanyIds are present.
        if(searchAttribute.getRelatedCompanyIds() != null && !searchAttribute.getRelatedCompanyIds().isEmpty()){
            for(List<Integer> batchRelatedCompanyIds : Lists.partition(searchAttribute.getRelatedCompanyIds(), BATCH_SIZE_FOR_SEARCH)) {
                SubscriptionSearchAttributes copyOfSubscriptionSearchAttributes = JsonSupport.deepCopy(searchAttribute);
                copyOfSubscriptionSearchAttributes.setRelatedCompanyIds(batchRelatedCompanyIds);
                Subscriptions batchSubscriptions = subscriptionsDao.searchSubscriptions(copyOfSubscriptionSearchAttributes, counter);
                subscriptions.add(batchSubscriptions);
            }
        }
        else{
            subscriptions.add(subscriptionsDao.searchSubscriptions(searchAttribute, counter));
            return subscriptions;
        }
        return subscriptions;
    }
    public ResultSheet getSubscriptionResultSheet(ModuleType moduleType,
                                                   SubscriptionSearchAttributes searchAttribute,
                                                   List<Subscription> subscriptionList) {
        Class<?> headerClass = SubscriptionHelper.getSubscriptionDetailClass(moduleType);

        List<Object> resultDetail = subscriptionList.stream()
                                                    .map(item -> createSubscriptionDetail(item))
                                                    .collect(Collectors.toList());

        return ResultSheet.builder()
                .name(searchAttribute.getModule().name())    // add module name as a sheet name
                .rowsOffSet(searchAttribute.getOffset() + 1)  // Row offset set is DB offset + 1 // due to we are entering header in sheet
                .results(Collections.unmodifiableList(resultDetail))
                .headerClass(headerClass)
                .addHeaders((searchAttribute.getOffset() == 0))
                .build();
    }

    private Object createSubscriptionDetail(Subscription subscription) {
        subscription.setEdiIdDescription(getEDIRelatedInformation(subscription));
        subscription.setAperakEdiIdDescription(getAPERAKEDIRelatedInformation(subscription));
        return SubscriptionHelper.getSubscriptionDetail(subscription);
    }

    private List<String> getEDIRelatedInformation(Subscription subscription) {

        List<Action> actionList = subscription.getEDIIDActions();

        if (!actionList.isEmpty()) {
            // call dao method and get information related
            // IPF ID(664) MFT ID(sasas) EDI ID(ss) Format Description(APERAK_D99B_OUT) MAP(sss)
            List<String> ipfIds = actionList.stream().map(Action::getRefId).collect(Collectors.toList());
            List<String> result = new ArrayList<>();
            for (String ipfId : ipfIds) {
                SubscriptionIPF ipf = networkParticipantService.getSubscriptionIPF(ipfId);
                if (null != ipf) {
                    result.add(SubscriptionHelper.getIPFAction(String.valueOf(ipf.getIntegrationProfileFormatId()), ipf.getMftId(),
                            ipf.getEdiId(), ipf.getFormatDescription(), ipf.getTransformerName()));
                }
            }
            return result;
        }
        return Collections.emptyList();
    }

    private List<String> getAPERAKEDIRelatedInformation(Subscription subscription) {
        List<Action> actionList = subscription.getAPERAKEDIIDActions();

        if (!actionList.isEmpty()) {
            // call dao method and get information related
            // IPF ID(664) MFT ID(sasas) EDI ID(ss) Format Description(APERAK_D99B_OUT) MAP(sss)
            List<String> ipfIds = actionList.stream().map(Action::getRefId).collect(Collectors.toList());
            List<String> result = new ArrayList<>();
            for (String ipfId : ipfIds) {
                SubscriptionIPF ipf = networkParticipantService.getSubscriptionIPF(ipfId);
                if (null != ipf) {
                    result.add(SubscriptionHelper.getIPFAction(String.valueOf(ipf.getIntegrationProfileFormatId()), ipf.getMftId(),
                            ipf.getEdiId(), ipf.getFormatDescription(), ipf.getTransformerName()));
                }
            }
            return result;
        }
        return Collections.emptyList();
        
    }
}
