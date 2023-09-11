/**
 * 
 */

package com.inttra.mercury.sifeed.builder;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.google.inject.Inject;
import com.inttra.mercury.common.exception.EDataSupplementationException;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.schema.sivalidate.v1.AddressType;
import com.inttra.mercury.common.schema.sivalidate.v1.AmountType;
import com.inttra.mercury.common.schema.sivalidate.v1.CargoType;
import com.inttra.mercury.common.schema.sivalidate.v1.ChargesType;
import com.inttra.mercury.common.schema.sivalidate.v1.ClassificationType;
import com.inttra.mercury.common.schema.sivalidate.v1.ClauseType;
import com.inttra.mercury.common.schema.sivalidate.v1.CommunicationDetailsType;
import com.inttra.mercury.common.schema.sivalidate.v1.ContactType;
import com.inttra.mercury.common.schema.sivalidate.v1.ControlTotalsType;
import com.inttra.mercury.common.schema.sivalidate.v1.CountryCodeType;
import com.inttra.mercury.common.schema.sivalidate.v1.DetailsType;
import com.inttra.mercury.common.schema.sivalidate.v1.DocumentType;
import com.inttra.mercury.common.schema.sivalidate.v1.EmergencyContactType;
import com.inttra.mercury.common.schema.sivalidate.v1.EquipmentSealType;
import com.inttra.mercury.common.schema.sivalidate.v1.EquipmentSizeTypeType;
import com.inttra.mercury.common.schema.sivalidate.v1.EquipmentType;
import com.inttra.mercury.common.schema.sivalidate.v1.EquipmentsType;
import com.inttra.mercury.common.schema.sivalidate.v1.HazardousDetailsType;
import com.inttra.mercury.common.schema.sivalidate.v1.IPayloadHeaderType;
import com.inttra.mercury.common.schema.sivalidate.v1.InnerInnerPackageType;
import com.inttra.mercury.common.schema.sivalidate.v1.LocationDateType;
import com.inttra.mercury.common.schema.sivalidate.v1.LocationType;
import com.inttra.mercury.common.schema.sivalidate.v1.ManifestFilingStatusType;
import com.inttra.mercury.common.schema.sivalidate.v1.MeasurementType;
import com.inttra.mercury.common.schema.sivalidate.v1.OceanTransportType;
import com.inttra.mercury.common.schema.sivalidate.v1.OuterPackageType;
import com.inttra.mercury.common.schema.sivalidate.v1.PackageDetailsType;
import com.inttra.mercury.common.schema.sivalidate.v1.PackageMarksType;
import com.inttra.mercury.common.schema.sivalidate.v1.PackageType;
import com.inttra.mercury.common.schema.sivalidate.v1.PartiesType;
import com.inttra.mercury.common.schema.sivalidate.v1.PartyIdentifierType;
import com.inttra.mercury.common.schema.sivalidate.v1.PartyType;
import com.inttra.mercury.common.schema.sivalidate.v1.PropertiesType;
import com.inttra.mercury.common.schema.sivalidate.v1.ReeferDetailsType;
import com.inttra.mercury.common.schema.sivalidate.v1.ReferenceType;
import com.inttra.mercury.common.schema.sivalidate.v1.ReferencesType;
import com.inttra.mercury.common.schema.sivalidate.v1.RequestedDocumentsType;
import com.inttra.mercury.common.schema.sivalidate.v1.SplitGoodsDetailsType;
import com.inttra.mercury.common.schema.sivalidate.v1.StructuredAddressType;
import com.inttra.mercury.common.schema.sivalidate.v1.TransportType;
import com.inttra.mercury.common.schema.sivalidate.v1.UnstructuredAddressType;
import com.inttra.mercury.common.schema.sivalidate.v1.ValidateSI;
import com.inttra.mercury.common.schema.sivalidate.v1.ValidateSIContentType;
import com.inttra.mercury.common.schema.sivalidate.v1.ValidateSITransactionType;
import com.inttra.mercury.common.schema.visibility.core.v1.AirFlowUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.BillOfLadingStatusTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.BillOfLadingTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.CommodityClassificationTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.ContactTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.CurrencyCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.EquipmentSupplierTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.LocationTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.ManifestFilerTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.MoveTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.PackingGroupCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.PartyTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.PaymentTermValues;
import com.inttra.mercury.common.schema.visibility.core.v1.ReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.SITypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.SealingPartyTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TemperatureUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VolumeUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.WeightUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.*;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSIPartInt.Transactions;
import com.inttra.mercury.common.schema.visibility.export.v1.PISICargoType.CargoLine;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIEquipmentType.EquipmentLocations;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIEquipmentType.EquipmentSeals;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIPackageDetailsType.GoodsClassification;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIPackageDetailsType.GoodsReferences;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIPackageDetailsType.SplitGoodsDetails;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIPropertiesType.Charges;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIPropertiesType.Comments;


import com.inttra.mercury.common.util.CStringUtil;
import com.inttra.mercury.sifeed.alias.CAliasService;
import com.inttra.mercury.sifeed.alias.EAliasNoDataFound;
import com.inttra.mercury.sifeed.alias.NAliasType;
import com.inttra.mercury.sifeed.alias.NEntityType;
import com.inttra.mercury.sifeed.service.SIFeedService;
import com.inttra.mercury.sifeed.util.CSIBuilderVO;
import com.inttra.mercury.sifeed.util.CSIContainerVO;
import com.inttra.mercury.sifeed.util.CSIFeedConstants;
import com.inttra.mercury.sifeed.util.CSILocationVO;
import com.inttra.mercury.sifeed.util.CSIPackageDescVO;
import com.inttra.mercury.sifeed.util.CSIReeferIndVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
/**
 * Builder class to build SI Kewill Payload
 * @author kmc002
 * @version last updated : Jun 25, 2013
 * @see
 */
@Slf4j
public class CSIFeedBuilder {
    
    private String sid = CSIFeedConstants.SID_VALUE;
    private int companyId = 0;
    private SIFeedService siFeedService;
    private CAliasService aliasService;

    @Inject
    public CSIFeedBuilder(SIFeedService siFeedService, CAliasService aliasService){
        this.siFeedService = siFeedService;
        this.aliasService = aliasService;
    }

    /**
     * build ExportSIKewill xml
     * @param validateSI
     * @return
     */
    public ExportSIPartInt buildKewillXML(ExportCoreHeaderType headerType, ValidateSI validateSI,
                                          CSIBuilderVO csiBuilderVO) throws EAliasNoDataFound, EDataSupplementationException {

        ExportSIPartInt exportSIKewill = new ExportSIPartInt();
        ExportSIPartInt.Transactions transactions = new ExportSIPartInt.Transactions();
        if(!StringUtils.isBlank(csiBuilderVO.getSid())){
            sid = csiBuilderVO.getSid();
        }
        // set the transaction
        try {
            if (null != validateSI && null != validateSI.getIPayloadBody()
                    && null != validateSI.getIPayloadBody().getTransactions()
                    && checkListIsEmpty(validateSI.getIPayloadBody().getTransactions().getTransaction())
                    && null != validateSI.getIPayloadBody().getTransactions().getTransaction().get(0)) {
                setTransactions(transactions, validateSI.getIPayloadBody().getTransactions().getTransaction().get(0),
                        csiBuilderVO);
            }
        } catch (EAliasNoDataFound ex) {
            throw ex;
        } catch (Exception e) {
            log.error(e.getMessage());
            EDataSupplementationException eDataSupplementationException = new EDataSupplementationException();
            eDataSupplementationException.setStackTrace(e.getStackTrace());
            eDataSupplementationException.setMessage(e.getMessage());
            throw eDataSupplementationException;
        }
        
        exportSIKewill.setHeader(headerType);
        if (null != transactions.getTransaction()) {
            exportSIKewill.setTransactions(transactions);
        }
        
        return exportSIKewill;
    }
    
    /**
     * set Transaction
     * @param transactions
     * @param validateSITransactionType
     * @param csiBuilderVO
     * @throws Exception
     */
    public void setTransactions(ExportSIPartInt.Transactions transactions, ValidateSITransactionType validateSITransactionType,
                                CSIBuilderVO csiBuilderVO) throws Exception {

        ExportPISITransactionType exportPISITransactionType = new ExportPISITransactionType();
        
        // sets content schema version
        exportPISITransactionType.setContentSchemaVersion(CSIFeedConstants.CONTENT_SCHEMA_VERSION);

        // sets the core transaction type
        exportPISITransactionType.setCoreTransactionType(PITransactionTypeValues.SHIPPING_INSTRUCTION);
        
        // sets content
        if (null != validateSITransactionType && null != validateSITransactionType.getContent()) {
            exportPISITransactionType
                    .setContent(buildContentType(validateSITransactionType.getContent(), csiBuilderVO));
        }
        
        // sets parties with access
        PIPartiesWithAccessType kePartiesWithAccessType = buildPartiesWithAccess(csiBuilderVO);
        if(checkListIsEmpty(kePartiesWithAccessType.getPartyIdentifier())){
            exportPISITransactionType.setPartiesWithAccess(kePartiesWithAccessType);
        }
        
        transactions.setTransaction(exportPISITransactionType);
    }
    
    /**
     * set PIPartiesWithAccessType Object
     * @param csiBuilderVO
     * @return
     */
    public PIPartiesWithAccessType buildPartiesWithAccess(CSIBuilderVO csiBuilderVO) {

        PIPartiesWithAccessType kePartiesWithAccessType = new PIPartiesWithAccessType();
        PIPartyIdentifierType kePartyIdentifierType = null;
        if (null != csiBuilderVO && checkListIsEmpty(csiBuilderVO.getCompanyId())) {
            for (String companyId : csiBuilderVO.getCompanyId()) {
                
                kePartyIdentifierType = new PIPartyIdentifierType();
                // set type
                kePartyIdentifierType.setType(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID);
                // set company id
                kePartyIdentifierType.setValue(companyId);
                
                kePartiesWithAccessType.getPartyIdentifier().add(kePartyIdentifierType);
            }
        }
        return kePartiesWithAccessType;
    }
    
    public PISIContentType buildContentType(ValidateSIContentType content, CSIBuilderVO csiBuilderVO) throws Exception {

        PISIContentType kesiContentType = new PISIContentType();
        
        // Sets the details
        if (null != content) {
            kesiContentType.setDetails(buildDetails(content, csiBuilderVO));
        }

        // Sets the properties
        if (null != content 
                && checkListIsEmpty(content.getProperties()) 
                && null != content.getProperties().get(0)) {
            kesiContentType.setProperties(buildProperties(content.getProperties().get(0), csiBuilderVO));
        }

        return kesiContentType;
    }
    
    /**
     * set PISIDetailsType object
     * @param content
     * @param csiBuilderVO
     * @return
     * @throws Exception
     */
    public PISIDetailsType buildDetails(ValidateSIContentType content, CSIBuilderVO csiBuilderVO) throws Exception {

        PISIDetailsType kesiDetailsType = new PISIDetailsType();
        DetailsType detailsType = null;
        if (checkListIsEmpty(content.getDetails()) && null != content.getDetails().get(0)) {
            
            detailsType = content.getDetails().get(0);
            
            // set references
            if (checkListIsEmpty(detailsType.getReferences()) && null != detailsType.getReferences().get(0)) {
                PISIHdrReferencesType kesiHdrReferencesType =
                        buildPISIHdrReferencesType(detailsType.getReferences().get(0));
                if (checkListIsEmpty(kesiHdrReferencesType.getReference())){
                    kesiDetailsType.setReferences(kesiHdrReferencesType);
                }
            }
            
            // Set parties
            if (null != content) {
                kesiDetailsType.setParties(buildPISIHdrPartiesType(content, csiBuilderVO));
            }
            
            // set transport
            if (checkListIsEmpty(detailsType.getTransport()) && null != detailsType.getTransport().get(0)) {
                kesiDetailsType.setTransport(buildPITransLocType(detailsType.getTransport().get(0), csiBuilderVO));
            }

            // set cargo
            if (checkListIsEmpty(detailsType.getCargo()) && null != detailsType.getCargo().get(0)) {
                PISICargoType cargoType = buildPISICargoType(detailsType.getCargo().get(0));
                if(null != cargoType && checkListIsEmpty(cargoType.getCargoLine())){
                    kesiDetailsType.setCargo(cargoType);
                }
            }

            // set Equipments
            if (checkListIsEmpty(detailsType.getEquipments()) && null != detailsType.getEquipments().get(0)) {
                kesiDetailsType
                        .setEquipments(buildPISIEquipmentsType(detailsType.getEquipments().get(0), csiBuilderVO));
            }
        }
        return kesiDetailsType;
    }
    
    /**
     * set PISIEquipmentsType object
     * @param equipmentsType
     * @param csiBuilderVO
     * @return
     */
    public PISIEquipmentsType buildPISIEquipmentsType(EquipmentsType equipmentsType, CSIBuilderVO csiBuilderVO)
            throws Exception {

        PISIEquipmentsType kesiEquipmentsType = new PISIEquipmentsType();
        PISIEquipmentType kesiEquipmentType = null;
         
        Map<String, CSIContainerVO> containerMap = null;
        try {
            if (null != csiBuilderVO && null != csiBuilderVO.getContainerVO()) {
                containerMap = csiBuilderVO.getContainerVO();
            }
        } catch (Exception e) {
            log.warn(e.getMessage());
        }
        
        for (EquipmentType type : equipmentsType.getEquipment()) {
           /* // up to 999 occurrences
            if (kesiEquipmentsType.getEquipment().size() >= 999) {
                break;
            }*/
            kesiEquipmentType = new PISIEquipmentType();
            
            String equipmentIdentifier = null;
            /* fetch equipment identifier */
            if (checkListIsEmpty(type.getEquipmentIdentifier())
                    && !StringUtils.isBlank(type.getEquipmentIdentifier().get(0))) {
                equipmentIdentifier = type.getEquipmentIdentifier().get(0);
            }
            
            CSIReeferIndVO csiReeferIndVO = null;
            /* retrieving details to corresponding Equipment identifier */
            if (null != csiBuilderVO && null != csiBuilderVO.getReeferInd()
                    && null != csiBuilderVO.getReeferInd().get(equipmentIdentifier)) {
                csiReeferIndVO = csiBuilderVO.getReeferInd().get(equipmentIdentifier);
            }
            // set equipment comment
            if (checkListIsEmpty(type.getEquipmentComments()) && checkComments(type.getEquipmentComments().toString())) {
                kesiEquipmentType.setComments(buildEquipmentComments(type.getEquipmentComments()));
            }
            // set gross volume
            if (checkListIsEmpty(type.getEquipmentGrossVolume()) && null != type.getEquipmentGrossVolume().get(0)) {
                PIVolumeType keVolumeType = buildPIVolumeType(type.getEquipmentGrossVolume().get(0));
                if(null != keVolumeType){
                    kesiEquipmentType.setEquipmentGrossVolume(keVolumeType);
                }
            }
            // set gross weight
            if (checkListIsEmpty(type.getEquipmentGrossWeight()) && null != type.getEquipmentGrossWeight().get(0)) {
                PIWeightType keWeightType = buildPIWeightType(type.getEquipmentGrossWeight().get(0));
                if(null != keWeightType){
                    kesiEquipmentType.setEquipmentGrossWeight(keWeightType);
                }
            }
            // set equipment identifier
            if (!StringUtils.isBlank(equipmentIdentifier)) {
                kesiEquipmentType.setEquipmentIdentifier(equipmentIdentifier);
            }
            // set equipment location
            if (checkListIsEmpty(type.getEquipmentLocation()) && null != type.getEquipmentLocation().get(0)) {
                PISIEquipmentType.EquipmentLocations equipmentLocations =
                        buildEquipmentLocations(type.getEquipmentLocation().get(0), containerMap);
                if (null != equipmentLocations) {
                    kesiEquipmentType.setEquipmentLocations(equipmentLocations);
                }
            }
            
            // set equipment references
            if (checkListIsEmpty(type.getEquipmentReferences()) && null != type.getEquipmentReferences().get(0)) {
                com.inttra.mercury.common.schema.visibility.export.v1.PISIEquipmentType.EquipmentReferences references =
                        buildEquipmentReferences(type.getEquipmentReferences().get(0));
                if (checkListIsEmpty(references.getReference())) {
                    kesiEquipmentType.setEquipmentReferences(references);
                }
            }
            // set equipment seals
            if (checkListIsEmpty(type.getEquipmentSeal())) {
                kesiEquipmentType.setEquipmentSeals(buildEquipmentSeals(type.getEquipmentSeal()));
            }
            // set equipment size type
            if (checkListIsEmpty(type.getEquipmentSizeType()) && null != type.getEquipmentSizeType().get(0)) {
            	PIEquipmentTypeType keEquipmentTypeType = buildPIEquipmentTypeType(type.getEquipmentSizeType().get(0),
                        csiReeferIndVO);
            	if(null != keEquipmentTypeType){
            		kesiEquipmentType.setEquipmentSizeType(keEquipmentTypeType);
            	}
            }
            // set equipment supplier
            if (checkListIsEmpty(type.getEquipmentSupplier())
                    && !StringUtils.isBlank(type.getEquipmentSupplier().get(0))) {
                try {
                    kesiEquipmentType.setEquipmentSupplier(EquipmentSupplierTypeValues.fromValue(type.getEquipmentSupplier().get(0)));
                    
                } catch (Exception e) {
                    log.warn(e.getMessage());
                }
            }
            // set equipment tare weight
            if (checkListIsEmpty(type.getEquipmentTareWeight()) && null != type.getEquipmentTareWeight().get(0)) {
                PIWeightType keWeightType2 = buildPIWeightType(type.getEquipmentTareWeight().get(0));
                if(null != keWeightType2){
                    kesiEquipmentType.setEquipmentTareWeight(keWeightType2);
                }
            }
            // set reefer details
            if (checkListIsEmpty(type.getReeferDetails()) && null != type.getReeferDetails().get(0)) {
                PISIReeferDetailsType kesiReeferDetailsType =
                        buildPISIReeferDetailsType(type.getReeferDetails().get(0), csiReeferIndVO);
                if (null != kesiReeferDetailsType)
                    kesiEquipmentType.setReeferDetails(kesiReeferDetailsType);
            }
            
            kesiEquipmentsType.getEquipment().add(kesiEquipmentType);
        }
        return kesiEquipmentsType;
    }
    
    /**
     * set PISIReeferDetailsType object
     * @param reeferDetailsType
     * @param csiReeferIndVO
     * @return
     */
    public PISIReeferDetailsType buildPISIReeferDetailsType(ReeferDetailsType reeferDetailsType,
            CSIReeferIndVO csiReeferIndVO) {

        PISIReeferDetailsType kesiReeferDetailsType = null;
        
        // set airflow
        if (checkListIsEmpty(reeferDetailsType.getAirFlow()) && null != reeferDetailsType.getAirFlow().get(0)) {
            PIAirFlowType keAirFlowType = buildPIAirFlowType(reeferDetailsType.getAirFlow().get(0));
            if (null != keAirFlowType) {
                kesiReeferDetailsType = getObject(PISIReeferDetailsType.class, kesiReeferDetailsType);
                kesiReeferDetailsType.setAirFlow(keAirFlowType);
            }
        }
        
        // set temperature control
        if (checkListIsEmpty(reeferDetailsType.getTemperatureControlInstructions())) {
            for (String controlinstructions : reeferDetailsType.getTemperatureControlInstructions()) {
                kesiReeferDetailsType = getObject(PISIReeferDetailsType.class, kesiReeferDetailsType);
                /*if (null != kesiReeferDetailsType
                        && kesiReeferDetailsType.getTemperatureControlInstructions().size() >= 9) {
                    break;
                }*/
                int index = 0;
                while (index < controlinstructions.length()) {
                   /* // Up to 99 occurrences
                    if ( kesiReeferDetailsType.getTemperatureControlInstructions().size() >= 9) {
                        break;
                    }*/
                    
                    kesiReeferDetailsType.getTemperatureControlInstructions().add(
                            controlinstructions.substring(index, Math.min(index + 512, controlinstructions.length())));
                    index += 512;
                }
            }
        }
        
        // set temperature
        if (checkListIsEmpty(reeferDetailsType.getTemperature()) && null != reeferDetailsType.getTemperature().get(0)) {
            PITemperatureType keTemperatureType = buildPITemperatureType(reeferDetailsType.getTemperature().get(0));
            if(null != keTemperatureType){
                kesiReeferDetailsType = getObject(PISIReeferDetailsType.class, kesiReeferDetailsType);
                if(keTemperatureType.getValue().compareTo(new BigDecimal(999)) != 0){
                    kesiReeferDetailsType.setTemperature(keTemperatureType);
                }else{
                    kesiReeferDetailsType.setInactiveReeferIndicator(IndicatorTypeValues.TRUE);
                }
            }
        }
        
        return kesiReeferDetailsType;
    }
    
    /**
     * set PIAirFlowType object
     * @param measurementType
     * @return
     */
    public PIAirFlowType buildPIAirFlowType(MeasurementType measurementType) {

        PIAirFlowType keAirFlowType = null;
        // set UOM
        if (!StringUtils.isBlank(measurementType.getUOM())) {
            keAirFlowType = new PIAirFlowType();
            
            String uomType = measurementType.getUOM();
            /* mapping MTQ to CBM and FTQ to CBF */
            if (CSIFeedConstants.MTQ.equals(uomType)) {
                uomType = CSIFeedConstants.CBM;
            }
            else if (CSIFeedConstants.FTQ.equals(uomType)) {
                uomType = CSIFeedConstants.CBF;
            }
            try {
                keAirFlowType.setUOM(AirFlowUOMTypeValues.valueOf(uomType));
            } catch (Exception e) {
                log.warn(e.getMessage());
            }
            
            // set value
            if (!StringUtils.isBlank(measurementType.getValue())) {
            	// QC 20120 round airflow to 3 precision
            	BigDecimal airflow = new BigDecimal(measurementType.getValue().trim());
                keAirFlowType.setValue(airflow.setScale(3, BigDecimal.ROUND_HALF_UP));
            }
        }
        return keAirFlowType;
    }
    
    /**
     * set PIEquipmentTypeType object
     * @param equipmentSizeTypeType
     * @param csiReeferIndVO
     * @return
     */
    public PIEquipmentTypeType buildPIEquipmentTypeType(EquipmentSizeTypeType equipmentSizeTypeType,
            CSIReeferIndVO csiReeferIndVO) {

        PIEquipmentTypeType keEquipmentTypeType = null;
        PIEquipmentCodeType keEquipmentCodeType = null;
        // set equipment size type
        if (!StringUtils.isBlank(equipmentSizeTypeType.getType())) {
        	keEquipmentCodeType = getObject(PIEquipmentCodeType.class, keEquipmentCodeType);
            keEquipmentCodeType.setType(PIEquipmentCodeTypeValues.valueOf(equipmentSizeTypeType.getType()));
        }
        // set value
        if (!StringUtils.isBlank(equipmentSizeTypeType.getCode())) {
        	keEquipmentCodeType = getObject(PIEquipmentCodeType.class, keEquipmentCodeType);
            keEquipmentCodeType.setValue(equipmentSizeTypeType.getCode());
        }
        // set code
        if(null != keEquipmentCodeType){
        	keEquipmentTypeType = getObject(PIEquipmentTypeType.class, keEquipmentTypeType);
        	keEquipmentTypeType.setCode(keEquipmentCodeType);
        }
        
        // set description, value from DB
        String description = null;
        /*
         * container description is set as equipment description, if container
         * description is empty then UI Description is set
         */
        if (null != csiReeferIndVO) {
            if (!StringUtils.isBlank(csiReeferIndVO.getContDescription())) {
                description = csiReeferIndVO.getContDescription();
            }
            else {
                if (!StringUtils.isBlank(csiReeferIndVO.getUiDescription()))
                    description = csiReeferIndVO.getUiDescription();
            }
            if (!StringUtils.isBlank(description)) {
            	keEquipmentTypeType = getObject(PIEquipmentTypeType.class, keEquipmentTypeType);
                keEquipmentTypeType.setDescription(description);
            }
        }
        
        return keEquipmentTypeType;
    }
    
    /**
     * set EquipmentSeals object
     * @param listEquipseal
     * @return
     */
    public EquipmentSeals buildEquipmentSeals(List<EquipmentSealType> listEquipseal) {

        EquipmentSeals equipmentSeals = new EquipmentSeals();
        PIEquipmentSealType equipmentSealType = null;
        for (EquipmentSealType sealType : listEquipseal) {
            /*// up to 99 occurrences
            if (equipmentSeals.getEquipmentSeal().size() >= 99) {
                break;
            }*/
            equipmentSealType = new PIEquipmentSealType();
            // set sealing type
            if (!StringUtils.isBlank(sealType.getSealingParty())) {
                try {
                    equipmentSealType.setSealingParty(SealingPartyTypeValues.fromValue(
                            sealType.getSealingParty()));
                } catch (Exception e) {
                    log.warn(e.getMessage());
                }
            }
            // set sealing value
            if (!StringUtils.isBlank(sealType.getValue())) {
                equipmentSealType.setValue(sealType.getValue());
            }
            
            equipmentSeals.getEquipmentSeal().add(equipmentSealType);
        }
        return equipmentSeals;
    }
    
    /**
     * set EquipmentReferences object
     * @param referencesType
     * @return
     */
    public com.inttra.mercury.common.schema.visibility.export.v1.PISIEquipmentType.EquipmentReferences buildEquipmentReferences(
            ReferencesType referencesType) {

        PISIEquipmentType.EquipmentReferences equipmentReferences = new PISIEquipmentType.EquipmentReferences();
        
        for (ReferenceType referenceType : referencesType.getReference()) {
            PISIEquipmentReferenceType kesiEquipmentReferenceType = null;
           /* // up to 9 occurrences
            if (equipmentReferences.getReference().size() >= 9) {
                break;
            }*/
            // set equipment reference type
            if (!StringUtils.isBlank(referenceType.getType())) {
                kesiEquipmentReferenceType = new PISIEquipmentReferenceType();
                try {
                    kesiEquipmentReferenceType.setType(PISIEquipmentRefTypeValues
                            .fromValue(ReferenceTypeValues.fromValue(referenceType.getType())));
                } catch (Exception e) {
                    log.warn(e.getMessage());
                }
                
                // set value
                if (!StringUtils.isBlank(referenceType.getValue())) {
                    kesiEquipmentReferenceType.setValue(referenceType.getValue());
                }
            }
            if (null != kesiEquipmentReferenceType) {
                equipmentReferences.getReference().add(kesiEquipmentReferenceType);
            }
        }
        
        return equipmentReferences;
    }
    
    public EquipmentLocations buildEquipmentLocations(LocationType locationType, Map<String, CSIContainerVO> containerMap)
            throws Exception {

        EquipmentLocations equipmentLocations = null;
        PISIEquipmentLocationType kesiEquipmentLocationType = null;
        PIShortLocationCCType keShortLocationCCType = null;
        //set city
        if (checkListIsEmpty(locationType.getLocationName()) && null != locationType.getLocationName().get(0)) {
            keShortLocationCCType = getObject(PIShortLocationCCType.class, keShortLocationCCType);
            keShortLocationCCType.setCity(locationType.getLocationName().get(0));
        }
        // set country details
        if (checkListIsEmpty(locationType.getCountryCode()) && null != locationType.getCountryCode().get(0)) {
            PICountryCodeType keCountryCodeType = buildCountryCodeType(locationType.getCountryCode().get(0));
            if(null != keCountryCodeType){
                keShortLocationCCType = getObject(PIShortLocationCCType.class, keShortLocationCCType);
                keShortLocationCCType.setCountry(keCountryCodeType);
            }
        }
        // set unloc
        String unloc = null;
        // set location identifier
        if(checkListIsEmpty(locationType.getLocationIdentifier()) 
                && null != locationType.getLocationIdentifier().get(0)
                && !StringUtils.isBlank(locationType.getLocationIdentifier().get(0).getType())) {
            PILocationIdentifierType keLocationIdentifierType = null;
            String identifier = locationType.getLocationIdentifier().get(0).getType();
            // if location identifier is UNLOC then set value from SIHarm
            // payload and if identifier is partnerAlias set from DB
            if (CSIFeedConstants.UNLOC.equalsIgnoreCase(identifier)
                    && !StringUtils.isBlank(locationType.getLocationIdentifier().get(0).getValue())) {
                keShortLocationCCType = getObject(PIShortLocationCCType.class, keShortLocationCCType);
                keLocationIdentifierType = new PILocationIdentifierType();
                keLocationIdentifierType.setType(PILocationIdentifierTypeValues.UNLOC);
                unloc = locationType.getLocationIdentifier().get(0).getValue().trim();
                keLocationIdentifierType.setValue(unloc);
            }
            else if (CSIFeedConstants.PARTNERALIAS.equalsIgnoreCase(identifier)
                    && !StringUtils.isBlank(locationType.getLocationIdentifier().get(0).getValue())) {
                keShortLocationCCType = getObject(PIShortLocationCCType.class, keShortLocationCCType);
                keLocationIdentifierType = new PILocationIdentifierType();
                keLocationIdentifierType.setType(PILocationIdentifierTypeValues.UNLOC);
                String alias = locationType.getLocationIdentifier().get(0).getValue().trim();
                
                int uncode = 0;
                try{
                    uncode= aliasService.getEntityId(alias, List.of(NAliasType.Geography, NAliasType.GeographyUIAlias), companyId, NEntityType.Organization);
                } catch (EAliasNoDataFound e) {
                    log.warn(e.getMessage());
                    throw new Exception("Alias could not be resolved");
                }catch(Exception e){
                    log.warn(e.getMessage());
                    throw new Exception("Alias could not be resolved");
                }
                
                for(CSIContainerVO csiContainerVO : containerMap.values()){
                    if(uncode == Integer.valueOf(csiContainerVO.getEntityId())){
                        unloc =  csiContainerVO.getCityUnCode();
                        break;
                    }
                }
                keLocationIdentifierType.setValue(unloc);
            }
            if (null != keLocationIdentifierType) {
                keShortLocationCCType.setLocationIdentifier(keLocationIdentifierType);
            }
        }
        
        // set literal
        if (null != containerMap && null != unloc && null != containerMap.get(unloc)
                && !StringUtils.isBlank(containerMap.get(unloc).getLocationLiteral())) {
            keShortLocationCCType = getObject(PIShortLocationCCType.class, keShortLocationCCType);
            keShortLocationCCType.setLocationSystemLiteral(containerMap.get(unloc).getLocationLiteral());
        }
        
        // set location details
        if (null != keShortLocationCCType) {
            kesiEquipmentLocationType = getObject(PISIEquipmentLocationType.class, kesiEquipmentLocationType);
            kesiEquipmentLocationType.setLocation(keShortLocationCCType);
        }
        // set location type
        if(null != kesiEquipmentLocationType){
            kesiEquipmentLocationType.setLocationType(PISIEquipmentLocTypeValues.CONTAINER_STUFFING_LOCATION);
        }
        /*if (!StringUtils.isBlank(locationType.getType())) {
            String type = locationType.getType();
            // Mapping 'Consolidator' to 'ContainerStuffingLocation'
            if (CSIFeedConstants.CONSOLIDATOR.equals(type) || CSIFeedConstants.CONT_STUFFING_LOC.equals(type)) {
                kesiEquipmentLocationType = getObject(PISIEquipmentLocationType.class, kesiEquipmentLocationType);
                kesiEquipmentLocationType.setLocationType(PISIEquipmentLocTypeValues.CONTAINER_STUFFING_LOCATION);
            }
        }*/
        if (null != kesiEquipmentLocationType) {
            equipmentLocations = getObject(EquipmentLocations.class, equipmentLocations);
            equipmentLocations.setLocation(kesiEquipmentLocationType);
        }
        return equipmentLocations;
    }
    
    /**
     * set PISIEquipmentType.Comments object
     * @param equipmentComments
     * @return
     */
    public PISIEquipmentType.Comments buildEquipmentComments(
            List<String> equipmentComments) {

        PISIEquipmentType.Comments comments = new PISIEquipmentType.Comments();
        PISIEquipmentCommentType commentType = null;
        
        for (String commentStringList : equipmentComments) {
            int index = 0;
            int length = comments.getComment().size();
           /* // Up to 9 occurrences
            if (length >= 9) {
                break;
            }*/
            // split comment to size of 512 characters.
            while (index < commentStringList.length()) {
                /*// Up to 9 occurrences
                if (length >= 9) {
                    break;
                }*/
                commentType = new PISIEquipmentCommentType();
                commentType.setType(PISIEquipmentCommentTypeValues.EQUIPMENT_COMMENTS);
                
                // set string value of 512 character length
                commentType.setValue(commentStringList.substring(index, Math.min(index + 512, commentStringList
                        .length())));
                index += 512;
                
                comments.getComment().add(commentType);
            }
        }
        return comments;
    }
    
    /**
     * set PISICargoType object
     * @param cargoType
     * @return
     * @throws Exception
     */
    public PISICargoType buildPISICargoType(CargoType cargoType) throws Exception {

        PISICargoType kesiCargoType = new PISICargoType();
        CargoLine cargoLine = null;
        for (com.inttra.mercury.common.schema.sivalidate.v1.CargoType.CargoLine cargLine : cargoType.getCargoLine()) {
            /*// up to 999 occurrences
            if (kesiCargoType.getCargoLine().size() >= 999) {
                break;
            }*/
            cargoLine = new CargoLine();
            // set cargo line number
            if (!StringUtils.isBlank(cargLine.getLineNumber())) {
                cargoLine.setLineNumber(Integer.parseInt(cargLine.getLineNumber()));
            }
            // set outer package
            if (checkListIsEmpty(cargLine.getOuterPackage()) && null != cargLine.getOuterPackage().get(0)) {
                cargoLine.setOuterPackage(buildPISIOuterPackageType(cargLine.getOuterPackage().get(0)));
            }
            kesiCargoType.getCargoLine().add(cargoLine);
        }
        return kesiCargoType;
    }
    
    /**
     * set PISIOuterPackageType object
     * @param outerPackageType
     * @return
     * @throws Exception
     */
    public PISIOuterPackageType buildPISIOuterPackageType(OuterPackageType outerPackageType) throws Exception {

        PISIOuterPackageType kesiOuterPackageType = new PISIOuterPackageType();
        // set package details
        if (checkListIsEmpty(outerPackageType.getPackageDetails())
                && null != outerPackageType.getPackageDetails().get(0)) {
            kesiOuterPackageType.setPackageDetails(buildPISIPackageDetailsType(outerPackageType.getPackageDetails()
                    .get(0)));
            
            // set house bill details
            PISIGoodsHouseBillDetailsType houseBillDetailsType =
                    buildPISIGoodsHouseBillDetailsType(outerPackageType.getPackageDetails().get(0));
            if (null != houseBillDetailsType) {
                kesiOuterPackageType.setHouseBillDetails(houseBillDetailsType);
            }
        }
        
        // set Inner package
        PISIInnerPackageType kesiInnerPackageType = null;
        for (com.inttra.mercury.common.schema.sivalidate.v1.InnerPackageType innerPackageType : outerPackageType
                .getInnerPackage()) {
           /* // up to 998 occurrences
            if (kesiOuterPackageType.getInnerPackage().size() >= 998) {
                break;
            }*/
            kesiInnerPackageType = new PISIInnerPackageType();
            
            // set inner package details
            if (checkListIsEmpty(innerPackageType.getPackageDetails())
                    && null != innerPackageType.getPackageDetails().get(0)) {
                kesiInnerPackageType.setPackageDetails(buildPISIPackageDetailsType(innerPackageType.getPackageDetails()
                        .get(0)));
            }
            // set inner house bill details
            if (checkListIsEmpty(innerPackageType.getPackageDetails())
                    && null != innerPackageType.getPackageDetails().get(0)) {
                kesiInnerPackageType.setHouseBillDetails(buildPISIGoodsHouseBillDetailsType(innerPackageType
                        .getPackageDetails().get(0)));
            }
            
            // set inner inner package
            PISIInnerInnerPackageType kesiInnerInnerPackageType = null;
            for (InnerInnerPackageType innerInnerPackageType : innerPackageType.getInnerInnerPackage()) {
                /*// up to 997 occurrences
                if (kesiInnerPackageType.getInnerInnerPackage().size() >= 997) {
                    break;
                }*/
                kesiInnerInnerPackageType = new PISIInnerInnerPackageType();
                // set inner inner package house bill details
                if (checkListIsEmpty(innerInnerPackageType.getPackageDetails())
                        && null != innerInnerPackageType.getPackageDetails().get(0)) {
                    kesiInnerInnerPackageType
                            .setHouseBillDetails(buildPISIGoodsHouseBillDetailsType(innerInnerPackageType
                                    .getPackageDetails().get(0)));
                    
                    // set inner inner package package details
                    kesiInnerInnerPackageType.setPackageDetails(buildPISIPackageDetailsType(innerInnerPackageType
                            .getPackageDetails().get(0)));
                }
                kesiInnerPackageType.getInnerInnerPackage().add(kesiInnerInnerPackageType);
            }
            kesiOuterPackageType.getInnerPackage().add(kesiInnerPackageType);
        }
        
        return kesiOuterPackageType;
    }
    
    /**
     * set PISIGoodsHouseBillDetailsType object
     * @param packageDetailsType
     * @return
     * @throws Exception
     */
    public PISIGoodsHouseBillDetailsType buildPISIGoodsHouseBillDetailsType(PackageDetailsType packageDetailsType)
            throws Exception {

        PISIGoodsHouseBillDetailsType kesiGoodsHouseBillDetailsType = null;
        // set compliance details
        if (checkListIsEmpty(packageDetailsType.getLCLManifestFilingStatus())) {
            PIGoodsComplianceDetailsType keGoodsComplianceDetailsType =
                    buildPIGoodsComplianceDetailsType(packageDetailsType.getLCLManifestFilingStatus());
            if (checkListIsEmpty(keGoodsComplianceDetailsType.getManifestFilingStatus())) {
                kesiGoodsHouseBillDetailsType =
                        getObject(PISIGoodsHouseBillDetailsType.class, kesiGoodsHouseBillDetailsType);
                kesiGoodsHouseBillDetailsType.setComplianceDetails(keGoodsComplianceDetailsType);
            }
        }
        // set goods parties
        if (checkListIsEmpty(packageDetailsType.getGoodsParties())) {
            PISIGoodsPartiesType kesiGoodsPartiesType =
                    buildPISIGoodsPartiesType(packageDetailsType.getGoodsParties().get(0));
            if (checkListIsEmpty(kesiGoodsPartiesType.getParty())) {
                kesiGoodsHouseBillDetailsType =
                        getObject(PISIGoodsHouseBillDetailsType.class, kesiGoodsHouseBillDetailsType);
                kesiGoodsHouseBillDetailsType.setGoodsParties(kesiGoodsPartiesType);
            }
        }
        // set carrier number and house bill number
        if (checkListIsEmpty(packageDetailsType.getGoodsReferences())
                && null != packageDetailsType.getGoodsReferences().get(0)
                && checkListIsEmpty(packageDetailsType.getGoodsReferences().get(0).getReference())) {
            // set house bill number
            String houseBillNumber = null;
            for (ReferenceType referenceType : packageDetailsType.getGoodsReferences().get(0).getReference()) {
                if (!StringUtils.isBlank(referenceType.getType())
                        && CSIFeedConstants.HOUSEBILLNUMBER.equalsIgnoreCase(referenceType.getType())) {
                    if (!StringUtils.isBlank(referenceType.getValue())) {
                        houseBillNumber = referenceType.getValue();
                        break;
                    }
                }
                
            }
            if (null != houseBillNumber) {
                kesiGoodsHouseBillDetailsType =
                        getObject(PISIGoodsHouseBillDetailsType.class, kesiGoodsHouseBillDetailsType);
                kesiGoodsHouseBillDetailsType.setHouseBillNumber(houseBillNumber);
            }
            // set carrier booking number
            String carrierBookingNumber = null;
            for (ReferenceType referenceType : packageDetailsType.getGoodsReferences().get(0).getReference()) {
                if (!StringUtils.isBlank(referenceType.getType())
                        && CSIFeedConstants.BOOKINGNUMBER.equalsIgnoreCase(referenceType.getType())) {
                    if (!StringUtils.isBlank(referenceType.getValue())) {
                        carrierBookingNumber = referenceType.getValue();
                        break;
                    }
                }
                
            }
            if (null != carrierBookingNumber) {
                kesiGoodsHouseBillDetailsType =
                        getObject(PISIGoodsHouseBillDetailsType.class, kesiGoodsHouseBillDetailsType);
                kesiGoodsHouseBillDetailsType.setCarrierBookingNumber(carrierBookingNumber);
            }
        }
        
        return kesiGoodsHouseBillDetailsType;
    }
    
    /**
     * set PISIGoodsPartiesType objects
     * @param partiesType
     * @return
     */
    public PISIGoodsPartiesType buildPISIGoodsPartiesType(PartiesType partiesType) {

        PISIGoodsPartiesType kesiGoodsPartiesType = new PISIGoodsPartiesType();
        
        for (PartyType partyType : partiesType.getParty()) {
            PISIGoodsPartyType kesiGoodsPartyType = null;
           /* // up to 2 occurrences
            if (kesiGoodsPartiesType.getParty().size() >= 2) {
                break;
            }*/
            
            /*
             * creating object after doing a null check so that empty tags are
             * not created in payload
             */
            if ((checkListIsEmpty(partyType.getAddress()) && null != partyType.getAddress().get(0) && checkListIsEmpty(partyType
                    .getAddress().get(0).getUnstructuredAddress()))
                    || (checkListIsEmpty(partyType.getPartyIdentifier()) && null != partyType.getPartyIdentifier().get(
                            0)) || (checkListIsEmpty(partyType.getRole()) && null != partyType.getRole().get(0))) {
                kesiGoodsPartyType = new PISIGoodsPartyType();
                
                // set address
                if (checkListIsEmpty(partyType.getAddress()) && null != partyType.getAddress().get(0)
                        && checkListIsEmpty(partyType.getAddress().get(0).getUnstructuredAddress())) {
                    kesiGoodsPartyType.setAddress(buildPISIUnstructuredAddressType(partyType.getAddress().get(0)
                            .getUnstructuredAddress(), null));
                }
                // set party identifier
                if (checkListIsEmpty(partyType.getPartyIdentifier()) && null != partyType.getPartyIdentifier().get(0)) {
                    PIPartyIdentifierType kePartyIdentifierType = buildPIPartyIdentifierType(partyType.getPartyIdentifier()
                            .get(0));
                    if(null != kePartyIdentifierType){
                        kesiGoodsPartyType.setPartyIdentifier(kePartyIdentifierType);
                    }
                }
                // set role
                if (checkListIsEmpty(partyType.getRole()) && null != partyType.getRole().get(0)) {
                    kesiGoodsPartyType.setRole(PISIGoodsPartyTypeValues.fromValue(PartyTypeValues.fromValue(partyType.getRole().get(0))));
                }
                // set party name
                for (String partyName : partyType.getPartyName()) {
                    /*// up to 2 occurrences
                    if (null != kesiGoodsPartyType && kesiGoodsPartyType.getPartyName().size() >= 2) {
                        break;
                    }*/
                    if (!StringUtils.isBlank(partyName)) {
                        kesiGoodsPartyType.getPartyName().add(partyName);
                    }
                }
                kesiGoodsPartiesType.getParty().add(kesiGoodsPartyType);
            }
        }
        return kesiGoodsPartiesType;
    }
    
    /**
     * set PIGoodsComplianceDetailsType object
     * @param lclManifestFilingStatus
     * @return
     * @throws Exception
     */
    public PIGoodsComplianceDetailsType buildPIGoodsComplianceDetailsType(
            List<ManifestFilingStatusType> lclManifestFilingStatus) throws Exception {

        PIGoodsComplianceDetailsType goodsComplianceDetailsType = new PIGoodsComplianceDetailsType();
        
        for (ManifestFilingStatusType manifestFilingStatusType : lclManifestFilingStatus) {
            PISIManifestFilingStatusType filingStatusType = null;
            
            /*
             * creating object after doing a null check so that empty tag is not
             * created in payload
             */
            if ((checkListIsEmpty(manifestFilingStatusType.getFiler()) && !StringUtils.isBlank(manifestFilingStatusType
                    .getFiler().get(0)))
                    || (checkListIsEmpty(manifestFilingStatusType.getFilerID()) && StringUtils
                            .isBlank(manifestFilingStatusType.getFilerID().get(0)))
                    || (checkListIsEmpty(manifestFilingStatusType.getFilingCountryCode()) && null != manifestFilingStatusType
                            .getFilingCountryCode().get(0))) {
                filingStatusType = new PISIManifestFilingStatusType();
                
                // set filer
                if (checkListIsEmpty(manifestFilingStatusType.getFiler())
                        && !StringUtils.isBlank(manifestFilingStatusType.getFiler().get(0))) {
                    try {
                        filingStatusType.setFiler(ManifestFilerTypeValues.fromValue(
                                manifestFilingStatusType.getFiler().get(0)));
                    } catch (Exception e) {
                        log.warn(e.getMessage());
                    }
                }
                // set filer id
                if (checkListIsEmpty(manifestFilingStatusType.getFilerID())
                        && !StringUtils.isBlank(manifestFilingStatusType.getFilerID().get(0))) {
                    filingStatusType.setFilerID(manifestFilingStatusType.getFilerID().get(0));
                }
                // set filing country code
                if (checkListIsEmpty(manifestFilingStatusType.getFilingCountryCode())
                        && null != manifestFilingStatusType.getFilingCountryCode().get(0)) {
                    PICountryCodeType keCountryCodeType = buildCountryCodeType(manifestFilingStatusType
                            .getFilingCountryCode().get(0));
                    if(null != keCountryCodeType){
                        filingStatusType.setFilingCountry(keCountryCodeType);
                    }
                }
                goodsComplianceDetailsType.getManifestFilingStatus().add(filingStatusType);
            }
        }
        return goodsComplianceDetailsType;
    }
    
    /**
     * set PISIPackageDetailsType object
     * @param packageDetailsType
     * @return
     * @throws Exception
     */
    public PISIPackageDetailsType buildPISIPackageDetailsType(PackageDetailsType packageDetailsType) throws Exception {

        PISIPackageDetailsType kesiPackageDetailsType = new PISIPackageDetailsType();
        // set export declaration type
        if (checkListIsEmpty(packageDetailsType.getExportDeclarationType())
                && !StringUtils.isBlank(packageDetailsType.getExportDeclarationType().get(0))) {
            try {
                kesiPackageDetailsType.setExportDeclarationType(PISIExportDecTypeValues
                        .fromValue(packageDetailsType.getExportDeclarationType().get(0)));
            } catch (Exception e) {
                log.warn(e.getMessage());
            }
        }
        
        // set goods classification
        GoodsClassification goodsClassification = null;
        if (checkListIsEmpty(packageDetailsType.getGoodsClassification())
                && null != packageDetailsType.getGoodsClassification().get(0)) {
            for (ClassificationType classificationType : packageDetailsType.getGoodsClassification().get(0)
                    .getClassification()) {
                /*
                 * // up to 149 occurrences if (null != goodsClassification &&
                 * goodsClassification.getClassification().size() >= 149) {
                 * break; }
                 */
                PISIClassificationType kesiClassificationType = null;
                if (!StringUtils.isBlank(classificationType.getType())) {
                    try {
                        PICommodityClassificationTypeValues typeValues =
                                PICommodityClassificationTypeValues.fromValue(CommodityClassificationTypeValues
                                        .fromValue(classificationType.getType()));
                        kesiClassificationType = new PISIClassificationType();
                        kesiClassificationType.setType(typeValues);
                        if (!StringUtils.isBlank(classificationType.getValue())) {
                            kesiClassificationType.setValue(classificationType.getValue());
                        }
                    } catch (Exception e) {
                        log.warn(e.getMessage());
                    }
                }
                if (null != kesiClassificationType) {
                    goodsClassification = getObject(GoodsClassification.class, goodsClassification);
                    goodsClassification.getClassification().add(kesiClassificationType);
                }
            }
        }
        if (null != goodsClassification) {
            kesiPackageDetailsType.setGoodsClassification(goodsClassification);
        }
        
        // set goods gross volume
        if (checkListIsEmpty(packageDetailsType.getGoodsGrossVolume())
                && null != packageDetailsType.getGoodsGrossVolume().get(0)) {
            PIVolumeType keVolumeType = buildPIVolumeType(packageDetailsType.getGoodsGrossVolume()
                    .get(0));
            if(null != keVolumeType){
                kesiPackageDetailsType.setGoodsGrossVolume(keVolumeType);
            }   
        }
        
        // set goods gross weight
        if (checkListIsEmpty(packageDetailsType.getGoodsGrossWeight())
                && null != packageDetailsType.getGoodsGrossWeight().get(0)) {
            PIWeightType keWeightType = buildPIWeightType(packageDetailsType.getGoodsGrossWeight()
                    .get(0));
            if(null != keWeightType){
                kesiPackageDetailsType.setGoodsGrossWeight(keWeightType);
            }
        }
        
        // set goods references
        if (checkListIsEmpty(packageDetailsType.getGoodsReferences())
                && null != packageDetailsType.getGoodsReferences().get(0)) {
            GoodsReferences goodsReferences = buildGoodsReferences(packageDetailsType.getGoodsReferences().get(0));
            if (checkListIsEmpty(goodsReferences.getReference())) {
                kesiPackageDetailsType.setGoodsReferences(goodsReferences);
            }
        }
        
        // set hazardous details
        if (checkListIsEmpty(packageDetailsType.getHazardousDetails())
                && null != packageDetailsType.getHazardousDetails().get(0)) {
            PISIHazardousDetailsType kesiHazardousDetailsType =
                    buildPISIHazardousDetailsType(packageDetailsType.getHazardousDetails());
            if (checkListIsEmpty(kesiHazardousDetailsType.getHazardousGoods())) {
                kesiPackageDetailsType.setHazardousDetails(kesiHazardousDetailsType);
            }
        }
        
        // set package count
        if (checkListIsEmpty(packageDetailsType.getPackageCount())){
        	// QC 20197 Set package count only if greater than 0 
        	String packageCount = packageDetailsType.getPackageCount().get(0);
        	if (!StringUtils.isBlank(packageCount) && Integer.parseInt(packageCount) > 0 ) {
        		kesiPackageDetailsType.setPackageCount(Integer.parseInt(packageCount));
        	}
        }
        
        // set package marks
        if (checkListIsEmpty(packageDetailsType.getPackageMarks())
                && null != packageDetailsType.getPackageMarks().get(0)) {
            PIPackageMarksType packageMarksType = buildPIPackageMarksType(packageDetailsType.getPackageMarks().get(0));
            if (null != packageMarksType)
                kesiPackageDetailsType.setPackageMarks(packageMarksType);
        }
        // set package type
        if (checkListIsEmpty(packageDetailsType.getPackageType()) && null != packageDetailsType.getPackageType().get(0)) {
            kesiPackageDetailsType.setPackageType(buildPIPackageTypeType(packageDetailsType.getPackageType().get(0)));
        }
        
        // set split goods details
        if (checkListIsEmpty(packageDetailsType.getSplitGoodsDetails())
                && null != packageDetailsType.getSplitGoodsDetails().get(0)) {
            SplitGoodsDetails goodsDetails = buildSplitGoodsDetails(packageDetailsType.getSplitGoodsDetails());
            if (checkListIsEmpty(goodsDetails.getSplitGoods())) {
                kesiPackageDetailsType.setSplitGoodsDetails(goodsDetails);
            }
        }
        
        // set goods description
        if (checkListIsEmpty(packageDetailsType.getGoodsDescription())
                && checkComments(packageDetailsType.getGoodsDescription().toString())) {
            for (String goodsDescp : packageDetailsType.getGoodsDescription()) {
                /*if (kesiPackageDetailsType.getGoodsDescription().size() >= 99) {
                    break;
                }*/
                int index = 0;
                while (index < goodsDescp.length()) {
                   /* // Up to 99 occurrences
                    if (kesiPackageDetailsType.getGoodsDescription().size() >= 99) {
                        break;
                    }*/
                    
                    kesiPackageDetailsType.getGoodsDescription().add(
                            goodsDescp.substring(index, Math.min(index + 512, goodsDescp.length())));
                    index += 512;
                }
            }
        }
        
        return kesiPackageDetailsType;
    }
    
    /**
     * set SplitGoodsDetails object
     * @param listGoodsDetails
     * @return
     */
    public SplitGoodsDetails buildSplitGoodsDetails(List<SplitGoodsDetailsType> listGoodsDetails) {

        SplitGoodsDetails splitGoodsDetails = new SplitGoodsDetails();
        
        for (SplitGoodsDetailsType goodsDetailsType : listGoodsDetails) {
            PISplitGoodsType goodsType = null;
            /*// up to 999 occurrences
            if (splitGoodsDetails.getSplitGoods().size() >= 999) {
                break;
            }*/
            
            /*
             * null check done to create object so that empty tags are not
             * created in payload
             */
            if ((checkListIsEmpty(goodsDetailsType.getGrossVolume()) && null != goodsDetailsType.getGrossVolume()
                    .get(0))
                    || (checkListIsEmpty(goodsDetailsType.getGrossWeight()) && null != goodsDetailsType
                            .getGrossWeight().get(0))
                    || (checkListIsEmpty(goodsDetailsType.getPackageCount()) && !StringUtils.isBlank(goodsDetailsType
                            .getPackageCount().get(0)))) {
                goodsType = new PISplitGoodsType();
                
                // set equipment identifier
                if (checkListIsEmpty(goodsDetailsType.getEquipmentIdentifier())
                        && !StringUtils.isBlank(goodsDetailsType.getEquipmentIdentifier().get(0))) {
                    goodsType.setEquipmentIdentifier(goodsDetailsType.getEquipmentIdentifier().get(0));
                }
                else {
                    goodsType.setEquipmentIdentifier(CSIFeedConstants.DEFAULT_EQUIPMENT_ID);
                }
                
                // set gross volume
                if (checkListIsEmpty(goodsDetailsType.getGrossVolume())
                        && null != goodsDetailsType.getGrossVolume().get(0)) {
                    PIVolumeType keVolumeType = buildPIVolumeType(goodsDetailsType.getGrossVolume().get(0));
                    if(null != keVolumeType){
                        goodsType.setGrossVolume(keVolumeType);
                    }
                }
                // set gross weight
                if (checkListIsEmpty(goodsDetailsType.getGrossWeight())
                        && null != goodsDetailsType.getGrossWeight().get(0)) {
                    PIWeightType keWeightType = buildPIWeightType(goodsDetailsType.getGrossWeight().get(0));
                    if(null != keWeightType){
                        goodsType.setGrossWeight(keWeightType);
                    }
                }
                // set package count
                if (checkListIsEmpty(goodsDetailsType.getPackageCount())){
                	// QC 20197 set package count only if it is greater than 0
                    String packageCount = goodsDetailsType.getPackageCount().get(0);    
                	if(!StringUtils.isBlank(packageCount) && Integer.parseInt(packageCount.trim()) > 0) {
                		goodsType.setPackageCount(Integer.parseInt(packageCount.trim()));
                	}
                }
                splitGoodsDetails.getSplitGoods().add(goodsType);
            }
        }
        return splitGoodsDetails;
    }
    
    /**
     * set PIPackageTypeType object
     * @param packageType
     * @return
     */
    public PIPackageTypeType buildPIPackageTypeType(PackageType packageType) {

        PIPackageTypeType packageTypeType = new PIPackageTypeType();
        // set code
        if (!StringUtils.isBlank(packageType.getCode())) {
            packageTypeType.setCode(packageType.getCode());
        }
        // set value
        if (!StringUtils.isBlank(packageType.getValue())) {
            packageTypeType.setValue(packageType.getValue());
        }
        else {
            /*
             * DB call to get the package description, by passing the SID and
             * ansi/edifact code
             */
            try {
                CSIPackageDescVO packageDesc = siFeedService.getPckgDetails(sid, packageType.getCode());
                if (!StringUtils.isBlank(packageDesc.getDescription())) {
                    packageTypeType.setValue(packageDesc.getDescription());
                }
            } catch (EDataSupplementationException de) {
                log.warn(de.getMessage());
            }
        }
        return packageTypeType;
    }
    
    /**
     * set PIPackageMarksType object
     * @param packageMarksType
     * @return
     */
    public PIPackageMarksType buildPIPackageMarksType(PackageMarksType packageMarksType) {

        PIPackageMarksType kePackageMarksType = null;
        for (String marks : packageMarksType.getMarks()) {
           /* // up to 50 occurrences
            if (null != kePackageMarksType && kePackageMarksType.getMarks().size() >= 50) {
                break;
            }
            */
            if (!StringUtils.isBlank(marks)) {
                kePackageMarksType = getObject(PIPackageMarksType.class, kePackageMarksType);
                kePackageMarksType.getMarks().add(marks);
            }
        }
        return kePackageMarksType;
    }
    
    /**
     * set PISIHazardousDetailsType object
     * @param listHazardousDetails
     * @return
     */
    public PISIHazardousDetailsType buildPISIHazardousDetailsType(List<HazardousDetailsType> listHazardousDetails) {

        PISIHazardousDetailsType kesiHazardousDetailsType = new PISIHazardousDetailsType();
        
        for (HazardousDetailsType hazardousDetailsType : listHazardousDetails) {
            PISIHazardousGoodsType kesiHazardousGoodsType = null;
           /* // up to 99 occurrences
            if (kesiHazardousDetailsType.getHazardousGoods().size() >= 99) {
                break;
            }*/
            
            /*
             * creating object after doing a null check so that empty tag is not
             * created in payload
             */
            if ((checkListIsEmpty(hazardousDetailsType.getIMOClassCode()) && null != hazardousDetailsType
                    .getIMOClassCode().get(0))
                    || (checkListIsEmpty(hazardousDetailsType.getIMDGPageNumber()) && null != hazardousDetailsType
                            .getIMDGPageNumber().get(0))
                    || (checkListIsEmpty(hazardousDetailsType.getPackingGroupCode()) && null != hazardousDetailsType
                            .getPackingGroupCode().get(0))
                    || (checkListIsEmpty(hazardousDetailsType.getUNDGNumber()) && null != hazardousDetailsType
                            .getUNDGNumber().get(0))
                    || (checkListIsEmpty(hazardousDetailsType.getProperShippingName()) && null != hazardousDetailsType
                            .getProperShippingName().get(0))
                    || (checkListIsEmpty(hazardousDetailsType.getFlashpointTemperature()) && null != hazardousDetailsType
                            .getFlashpointTemperature().get(0))
                    || (checkListIsEmpty(hazardousDetailsType.getEMSNumber()) && null != hazardousDetailsType
                            .getEMSNumber().get(0))
                    || (checkListIsEmpty(hazardousDetailsType.getEmergencyContact()) && null != hazardousDetailsType
                            .getEmergencyContact().get(0))
                    || (checkListIsEmpty(hazardousDetailsType.getPlacardInformation()))
                    || ( checkListIsEmpty(hazardousDetailsType.getHazardousGoodsComments()) && checkComments(hazardousDetailsType
                            .getHazardousGoodsComments().toString()))) {
                
                kesiHazardousGoodsType = new PISIHazardousGoodsType();
                
                // set IMO class code
                if (checkListIsEmpty(hazardousDetailsType.getIMOClassCode())
                        && !StringUtils.isBlank(hazardousDetailsType.getIMOClassCode().get(0))) {
                    kesiHazardousGoodsType.setIMOClassCode(hazardousDetailsType.getIMOClassCode().get(0));
                }
                // set IMDG page number
                if (checkListIsEmpty(hazardousDetailsType.getIMDGPageNumber())
                        && !StringUtils.isBlank(hazardousDetailsType.getIMDGPageNumber().get(0))) {
                    kesiHazardousGoodsType.setIMDGPageNumber(hazardousDetailsType.getIMDGPageNumber().get(0));
                }
                // set packaging group code
                if (checkListIsEmpty(hazardousDetailsType.getPackingGroupCode())
                        && null != hazardousDetailsType.getPackingGroupCode().get(0)) {
                    try {
                        kesiHazardousGoodsType.setPackingGroupCode(PackingGroupCodeTypeValues.fromValue(
                                        hazardousDetailsType.getPackingGroupCode().get(0)));
                    } catch (Exception e) {
                        log.warn(e.getMessage());
                    }
                }
                // set UNDG number
                if (checkListIsEmpty(hazardousDetailsType.getUNDGNumber())
                        && !StringUtils.isBlank(hazardousDetailsType.getUNDGNumber().get(0))) {
                    kesiHazardousGoodsType.setUNDGNumber(new BigInteger(hazardousDetailsType.getUNDGNumber().get(0).trim()));
                }
                // set proper shipping name
                if (checkListIsEmpty(hazardousDetailsType.getProperShippingName())){
                	//QC 20117 Truncate exceeding 90 chars
                	String shippingName = hazardousDetailsType.getProperShippingName().get(0);
                	if(!StringUtils.isBlank(shippingName)) {
                		kesiHazardousGoodsType.setProperShippingName(CSIFeedUtil.subString(shippingName,90));
                	}
                }
                // set flash point temperature
                if (checkListIsEmpty(hazardousDetailsType.getFlashpointTemperature())
                        && null != hazardousDetailsType.getFlashpointTemperature().get(0)) {
                    PITemperatureType temperatureType = buildPITemperatureType(hazardousDetailsType
                            .getFlashpointTemperature().get(0));
                    if(null != temperatureType){
                        kesiHazardousGoodsType.setFlashpointTemperature(temperatureType);
                    }
                }
                // set EMS number
                if (checkListIsEmpty(hazardousDetailsType.getEMSNumber())
                        && !StringUtils.isBlank(hazardousDetailsType.getEMSNumber().get(0))) {
                    kesiHazardousGoodsType.setEMSNumber(hazardousDetailsType.getEMSNumber().get(0));
                }
                // set contacts details
                if (checkListIsEmpty(hazardousDetailsType.getEmergencyContact())
                        && null != hazardousDetailsType.getEmergencyContact().get(0)) {
                    PIHazardousGoodsContactsType goodsContactsType =
                            buildPIHazardousGoodsContactsType(hazardousDetailsType.getEmergencyContact().get(0));
                    if (null != goodsContactsType)
                        kesiHazardousGoodsType.setContacts(goodsContactsType);
                }
                // set placard information
                if (checkListIsEmpty(hazardousDetailsType.getPlacardInformation())) {
                    for (String placardInformation : hazardousDetailsType.getPlacardInformation()) {
                        /*if (kesiHazardousGoodsType.getPlacardInformation().size() >= 99) {
                            break;
                        }*/
                        if(!StringUtils.isBlank(placardInformation)){
                        kesiHazardousGoodsType.getPlacardInformation().add(
                                placardInformation.substring(0, Math.min(512, placardInformation.length())));
                        }
                    }
                }
                
                // set hazardous goods comment
                if (checkListIsEmpty(hazardousDetailsType.getHazardousGoodsComments())
                        && checkComments(hazardousDetailsType.getHazardousGoodsComments().toString())) {
                    // split the comments into string of 512 characters and put
                    // them
                    // into list
                    int index = 0;
                    String commentString =
                        hazardousDetailsType.getHazardousGoodsComments().toString().replace(
                                    CSIFeedConstants.START_SBRACKET, CSIFeedConstants.EMPTY_STRING).replace(
                                    CSIFeedConstants.END_SBRACKET, CSIFeedConstants.EMPTY_STRING).trim();
                    
                    if (!StringUtils.isBlank(commentString)) {
                        for (String goodsCommentsList : hazardousDetailsType.getHazardousGoodsComments()) {
                           /* // Up to 99 occurrences
                            if (kesiHazardousGoodsType.getHazardousGoodsComments().size() >= 99) {
                                break;
                            }*/
                            while (index < goodsCommentsList.length()) {
                               /* // Up to 99 occurrences
                                if (kesiHazardousGoodsType.getHazardousGoodsComments().size() >= 99) {
                                    break;
                                }*/
                                
                                kesiHazardousGoodsType.getHazardousGoodsComments().add(
                                        goodsCommentsList.substring(index, Math.min(index + 512, goodsCommentsList
                                                .length())));
                                index += 512;
                            }
                        }
                    }
                    
                }
                kesiHazardousDetailsType.getHazardousGoods().add(kesiHazardousGoodsType);
            }
        }
        return kesiHazardousDetailsType;
    }
    
    /**
     * set PIHazardousGoodsContactsType object
     * @param emergencyContactType
     * @return
     */
    public PIHazardousGoodsContactsType buildPIHazardousGoodsContactsType(EmergencyContactType emergencyContactType) {

        PIHazardousGoodsContactsType keHazardousGoodsContactsType = null;
        PIHazardousGoodsContactType hazardousGoodsContactType = null;
        // set contact name
        if (checkListIsEmpty(emergencyContactType.getEmergencyContactName())
                && !StringUtils.isBlank(emergencyContactType.getEmergencyContactName().get(0))) {
            hazardousGoodsContactType = getObject(PIHazardousGoodsContactType.class, hazardousGoodsContactType);
            hazardousGoodsContactType.setName(emergencyContactType.getEmergencyContactName().get(0));
        }
        // set contact phone
        if (checkListIsEmpty(emergencyContactType.getEmergencyContactPhone())
                && !StringUtils.isBlank(emergencyContactType.getEmergencyContactPhone().get(0))) {
            hazardousGoodsContactType = getObject(PIHazardousGoodsContactType.class, hazardousGoodsContactType);
            hazardousGoodsContactType.setPhone(emergencyContactType.getEmergencyContactPhone().get(0));
        }//set Hazardous goods contact
        if (null != hazardousGoodsContactType) {
            keHazardousGoodsContactsType = getObject(PIHazardousGoodsContactsType.class, keHazardousGoodsContactsType);
            keHazardousGoodsContactsType.setContact(hazardousGoodsContactType);
        }
        return keHazardousGoodsContactsType;
    }
    
    /**
     * set PITemperatureType object
     * @param measurementType
     * @return
     */
    public PITemperatureType buildPITemperatureType(MeasurementType measurementType) {

        PITemperatureType keTemperatureType = null;
        // set temperature UOM
        if (!StringUtils.isBlank(measurementType.getUOM())) {
            try {
                TemperatureUOMTypeValues typeValues = TemperatureUOMTypeValues.valueOf(measurementType.getUOM());
                keTemperatureType = new PITemperatureType();
                keTemperatureType.setUOM(typeValues);
                
                // set temperature value
                if (!StringUtils.isBlank(measurementType.getValue())) {
                    keTemperatureType.setValue(new BigDecimal(measurementType.getValue().trim()));
                }
            } catch (Exception e) {
                log.warn(e.getMessage());
            }
        }
        return keTemperatureType;
    }
    
    /**
     * set GoodsReferences
     * @param referencesType
     * @return
     */
    public GoodsReferences buildGoodsReferences(ReferencesType referencesType) {

        GoodsReferences goodsReferences = new GoodsReferences();
        PISIGoodsReferenceType kesiGoodsReferenceType = null;
        for (ReferenceType referenceType : referencesType.getReference()) {
            
            /*// up to 999 occurrences
            if (goodsReferences.getReference().size() >= 999) {
                break;
            }*/
            
            // set goods reference type
            if (!StringUtils.isBlank(referenceType.getType())) {
                String refernceType = referenceType.getType();
                // Map 'ConsigneeReferenceNumber' to 'ConsigneeOrderNumber'
                if (CSIFeedConstants.CONS_REFERNCE_NO.equals(refernceType)
                        || CSIFeedConstants.CONS_ORDER_NO.equals(refernceType)) {
                    refernceType = CSIFeedConstants.CONS_ORDER_NO;
                }
                // Map 'ExportRegistryNumber' to 'ExportReferenceNumber'
                else if (CSIFeedConstants.EXPRT_REG_NO.equals(refernceType)
                        || CSIFeedConstants.EXPRT_REF_NO.equals(refernceType)) {
                    refernceType = CSIFeedConstants.EXPRT_REF_NO;
                }
                try {
                    PISIGoodsReferenceTypeValues type =PISIGoodsReferenceTypeValues.fromValue(
                                    ReferenceTypeValues.fromValue(refernceType));
                    kesiGoodsReferenceType = new PISIGoodsReferenceType();
                    kesiGoodsReferenceType.setType(type);
                    // set the value
                    if (!StringUtils.isBlank(referenceType.getValue())) {
                        kesiGoodsReferenceType.setValue(referenceType.getValue());
                    }
                    goodsReferences.getReference().add(kesiGoodsReferenceType);
                } catch (Exception e) {
                    log.warn(e.getMessage());
                }
            }
        }
        return goodsReferences;
    }
    
    /**
     * set PIWeightType
     * @param measurementType
     * @return
     */
    public PIWeightType buildPIWeightType(MeasurementType measurementType) {

        PIWeightType keWeightType = null;
        // set weight UOM
        if (!StringUtils.isBlank(measurementType.getUOM()) && !StringUtils.isBlank(measurementType.getValue())) {
            try {
                WeightUOMTypeValues typeValues = WeightUOMTypeValues.valueOf(measurementType.getUOM());
                keWeightType = new PIWeightType();
                keWeightType.setUOM(typeValues);
                // set weight value - QC 20120 round the value to 3 precision
                BigDecimal weight = new BigDecimal(measurementType.getValue().trim());
                keWeightType.setValue(weight.setScale(3, BigDecimal.ROUND_HALF_UP));
            } catch (Exception e) {
                log.warn(e.getMessage());
            }
        }
        
        return keWeightType;
    }
    
    /**
     * set PIVolumeType object
     * @param measurementType
     * @return
     */
    public PIVolumeType buildPIVolumeType(MeasurementType measurementType) {

        PIVolumeType keVolumeType = null;
        // set volume UOM
        if (!StringUtils.isBlank(measurementType.getUOM()) && !StringUtils.isBlank(measurementType.getValue())) {
            try {
                VolumeUOMTypeValues typeValues = VolumeUOMTypeValues.valueOf(measurementType.getUOM());
                keVolumeType = new PIVolumeType();
                keVolumeType.setUOM(typeValues);
                // set value - QC 20120 round value to 4 precision
                BigDecimal volume = new BigDecimal(measurementType.getValue().trim());
                keVolumeType.setValue(volume.setScale(4, BigDecimal.ROUND_HALF_UP));
            } catch (Exception e) {
                log.warn(e.getMessage());
            }
        }
        
        return keVolumeType;
    }
    
    /**
     * set PITransLocType object
     * @param transportType
     * @param csiBuilderVO
     * @return
     * @throws Exception
     */
    public PITransLocType buildPITransLocType(TransportType transportType, CSIBuilderVO csiBuilderVO) throws Exception {

        PITransLocType transLocType = new PITransLocType();
        TransLocCarriageType transLocCarriageType = new TransLocCarriageType();
        // set carrier SCAC
        if (checkListIsEmpty(transportType.getCarrierSCAC())
                && !StringUtils.isBlank(transportType.getCarrierSCAC().get(0))) {
                
            transLocCarriageType.setCarrierSCAC(transportType.getCarrierSCAC().get(0));
        }
        
        // set conveyance number
        if (checkListIsEmpty(transportType.getOceanTransport()) && null != transportType.getOceanTransport().get(0)
                && checkListIsEmpty(transportType.getOceanTransport().get(0).getVoyageNumber())
                && !StringUtils.isBlank(transportType.getOceanTransport().get(0).getVoyageNumber().get(0))) {
            transLocCarriageType.setConveyanceNumber(transportType.getOceanTransport().get(0).getVoyageNumber().get(0));
        }
        
        // set mode
        if (checkListIsEmpty(transportType.getOceanTransport()) && null != transportType.getOceanTransport().get(0)
                && checkListIsEmpty(transportType.getOceanTransport().get(0).getMode())
                && null != transportType.getOceanTransport().get(0).getMode().get(0)) {
            // Mapping 'Maritime' to 'MaritimeTransport'
            String mode = transportType.getOceanTransport().get(0).getMode().get(0);
            if (CSIFeedConstants.MARITIME.equals(mode) || CSIFeedConstants.MARITIME_TRANS.equals(mode)) {
                transLocCarriageType.setMode(TransLocModeTypeValues.MARITIME_TRANSPORT);
            }
        }
        
        // set transport stage
        transLocCarriageType.setTransportStage(TransLocStageTypeValues.MAIN_CARRIAGE);
        
        // set vessel details
        if (checkListIsEmpty(transportType.getOceanTransport()) && null != transportType.getOceanTransport().get(0)
                && checkListIsEmpty(transportType.getOceanTransport().get(0).getVesselName())
                && null != transportType.getOceanTransport().get(0).getVesselName().get(0)) {
            TransLocVesselType transLocVesselType = buildTransLocVesselType(transportType.getOceanTransport().get(0), csiBuilderVO);
            if(null != transLocVesselType){
                transLocCarriageType.setVessel(transLocVesselType);
            }
        }
        
        // sets carriage
        transLocType.setCarriage(transLocCarriageType);
        
        // set location details from transport/location
        PITransLocLocationsType keTransLocLocationsType = new PITransLocLocationsType();
        if (checkListIsEmpty(transportType.getLocation())) {
            buildPITransLocLocationsType(transportType.getLocation(), csiBuilderVO, keTransLocLocationsType);
        }
        // setting location details from transport/oceantransport/location
        if (checkListIsEmpty(transportType.getOceanTransport()) && null != transportType.getOceanTransport().get(0)
                && checkListIsEmpty(transportType.getOceanTransport().get(0).getLocation())) {
            buildPITransLocLocationsType(transportType.getOceanTransport().get(0).getLocation(), csiBuilderVO,
                    keTransLocLocationsType);
        }
        if (checkListIsEmpty(keTransLocLocationsType.getLocationDetails())) {
            transLocType.setLocations(keTransLocLocationsType);
        }
        
        return transLocType;
    }
    
    /**
     * set PITransLocLocationsType object
     * @param listLocationType
     * @param csiBuilderVO
     * @return
     * @throws Exception 
     */
    public void buildPITransLocLocationsType(List<LocationType> listLocationType,
            CSIBuilderVO csiBuilderVO, PITransLocLocationsType keTransLocLocationsType) throws Exception {

        PITransLocLocationType keTransLocLocationType = null;
        PIShortLocationType keShortLocationType = null;
        
        Map<String, CSILocationVO> csiLocationVOMap = null;
        try {
            if (null != csiBuilderVO && null != csiBuilderVO.getCsiLocationVO()) {
                csiLocationVOMap = csiBuilderVO.getCsiLocationVO();
            }
        } catch (Exception e) {log.warn(e.getMessage());}
        
        for (LocationType locationType : listLocationType) {
            /*// up to 5 occurrences
            if (keTransLocLocationsType.getLocationDetails().size() >= 5) {
                break;
            }*/
            
            keTransLocLocationType = new PITransLocLocationType();
            keShortLocationType = new PIShortLocationType();
            // set city
            String cityName = null;
            if (checkListIsEmpty(locationType.getLocationName())
                    && !StringUtils.isBlank(locationType.getLocationName().get(0))) {
                cityName = locationType.getLocationName().get(0);
                keShortLocationType.setCity(cityName);
            }
            // set country
            if (checkListIsEmpty(locationType.getCountryCode()) && null != locationType.getCountryCode().get(0)
                    && !StringUtils.isBlank(locationType.getCountryCode().get(0).getValue())) {
                keShortLocationType.setCountry(locationType.getCountryCode().get(0).getValue());
            }
            String unloc = null;
            // set the location identifier
            if (checkListIsEmpty(locationType.getLocationIdentifier())
                    && null != locationType.getLocationIdentifier().get(0)
                    && !StringUtils.isBlank(locationType.getLocationIdentifier().get(0).getType())) {
                String identifier = locationType.getLocationIdentifier().get(0).getType();
                PILocationIdentifierType keLocationIdentifierType = null;
                // if location identifier is UNLOC then set value from SIHarm
                // payload and if identifier is partnerAlias set from DB
                
                if (CSIFeedConstants.UNLOC.equalsIgnoreCase(identifier) 
                        && checkListIsEmpty(locationType.getLocationIdentifier())
                        && null != locationType.getLocationIdentifier().get(0)
                        && !StringUtils.isBlank(locationType.getLocationIdentifier().get(0).getValue())) {
                    keLocationIdentifierType = new PILocationIdentifierType();
                    keLocationIdentifierType.setType(PILocationIdentifierTypeValues.UNLOC);
                    unloc = locationType.getLocationIdentifier().get(0).getValue().trim();
                    keLocationIdentifierType.setValue(unloc);
                }
                else if(CSIFeedConstants.PARTNERALIAS.equalsIgnoreCase(identifier)
                        && !StringUtils.isBlank(locationType.getLocationIdentifier().get(0).getValue())) {
                        keLocationIdentifierType = new PILocationIdentifierType();
                        keLocationIdentifierType.setType(PILocationIdentifierTypeValues.UNLOC);
                        String alias = locationType.getLocationIdentifier().get(0).getValue().trim();
                        int uncode = 0;
                        try{
                        uncode= aliasService.getEntityId(alias, List.of(NAliasType.Geography, NAliasType.GeographyUIAlias), companyId,
                                        NEntityType.Organization);
                        }catch (EAliasNoDataFound e) {
                            log.warn(e.getMessage());
                            throw e;
                        }catch(Exception e){
                            log.warn(e.getMessage());
                            throw new Exception("Alias could not be resolved");
                        }
                        
                        for(CSILocationVO csiLocationVO : csiLocationVOMap.values()){
                            if(uncode == Integer.valueOf(csiLocationVO.getEntityId())){
                                unloc =  csiLocationVO.getCityUnCode();
                                break;
                            }
                        }
                        keLocationIdentifierType.setValue(unloc);
                        
                }
                
                if (null != keLocationIdentifierType) {
                    keShortLocationType.setLocationIdentifier(keLocationIdentifierType);
                }
            }
            
            // set location literal
            if (null != csiLocationVOMap && null != unloc && null != csiLocationVOMap.get(unloc)
                    && !StringUtils.isBlank(csiLocationVOMap.get(unloc).getLocationLiteral())) {
                keShortLocationType.setLocationSystemLiteral(csiLocationVOMap.get(unloc).getLocationLiteral());
                
            }
            
            // set location
            keTransLocLocationType.setLocation(keShortLocationType);
            
            // set location type
            if (!StringUtils.isBlank(locationType.getType())) {
                try {
                    keTransLocLocationType.setLocationType(SITransLocLocationTypeValues.fromValue(
                                    LocationTypeValues.fromValue(locationType.getType())));
                } catch (Exception e) {
                    log.warn(e.getMessage());
                }
            }
            
            keTransLocLocationsType.getLocationDetails().add(keTransLocLocationType);
        }
    }
    
    /**
     * set TransLocVesselType object
     * @param oceanTransportType
     * @return
     */
    public TransLocVesselType buildTransLocVesselType(OceanTransportType oceanTransportType, CSIBuilderVO csiBuilderVO) {

        TransLocVesselType transLocVesselType = null;
        // set Lloyds code
        String lloydsCode = null;
        
        if (checkListIsEmpty(oceanTransportType.getLloydsCode())
                && !StringUtils.isBlank(oceanTransportType.getLloydsCode().get(0))) {
            
            lloydsCode = oceanTransportType.getLloydsCode().get(0);
            transLocVesselType = getObject(TransLocVesselType.class, transLocVesselType);
            transLocVesselType.setLloydsCode(lloydsCode);
        }
        // set vessel flag
        if (null != csiBuilderVO && null != lloydsCode && null != csiBuilderVO.getVesselDetails() 
                && !StringUtils.isBlank(csiBuilderVO.getVesselDetails().get(lloydsCode))) {
            CountryCodeType countryCodeType = new CountryCodeType();
            countryCodeType.setValue(csiBuilderVO.getVesselDetails().get(lloydsCode));
            PICountryCodeType keCountryCodeType = buildCountryCodeType(countryCodeType);
            if (null != keCountryCodeType) {
            	transLocVesselType = getObject(TransLocVesselType.class, transLocVesselType);
                transLocVesselType.setVesselFlagCountryCode(keCountryCodeType);
            }
        }
        
        // set vessel name
        if (checkListIsEmpty(oceanTransportType.getVesselName())
                && !StringUtils.isBlank(oceanTransportType.getVesselName().get(0))) {
        	transLocVesselType = getObject(TransLocVesselType.class, transLocVesselType);
            transLocVesselType.setVesselName(oceanTransportType.getVesselName().get(0));
        }
        
        return transLocVesselType;
    }
    
    /**
     * set PISIHdrPartiesType objects
     * @param content
     * @return
     * @throws Exception
     */
    public PISIHdrPartiesType buildPISIHdrPartiesType(ValidateSIContentType content, CSIBuilderVO csiBuilderVO) throws Exception {

        PISIHdrPartiesType kesiHdrPartiesType = new PISIHdrPartiesType();
        
        PISIHdrPartyType kesiHdrPartyType = null;
        if (checkListIsEmpty(content.getDetails()) && null != content.getDetails().get(0)
                && checkListIsEmpty(content.getDetails().get(0).getParties())
                && null != content.getDetails().get(0).getParties().get(0)
                && checkListIsEmpty(content.getDetails().get(0).getParties().get(0).getParty())) {
            
            for (PartyType partyType : content.getDetails().get(0).getParties().get(0).getParty()) {
                /*// up to 17 occurrences
                if (kesiHdrPartiesType.getParty().size() >= 17) {
                    break;
                }*/
                
                
                // set role
                String partyRole = null;
                if (checkListIsEmpty(partyType.getRole()) && !StringUtils.isBlank(partyType.getRole().get(0))) {
                    
                    partyRole = partyType.getRole().get(0);
                    try {
                        PISIHdrPartyTypeValues partyRoleType = PISIHdrPartyTypeValues.fromValue(
                                PartyTypeValues.fromValue(partyRole));
                        
                        kesiHdrPartyType = new PISIHdrPartyType();
                        
                        kesiHdrPartyType.setRole(partyRoleType);
                        
                        // set address type
                        if (checkListIsEmpty(partyType.getAddress())) {
                            PIAddressType keAddressType = buildAddressType(partyType.getAddress(), partyRole);
                            if (null != keAddressType) {
                                kesiHdrPartyType.setAddress(keAddressType);
                            }
                        }
                        
                        // set contacts
                        if (checkListIsEmpty(partyType.getContact())) {
                            PIContactsType keContactsType = buildPIContactsType(partyType.getContact());
                            if (checkListIsEmpty(keContactsType.getContact()))
                                kesiHdrPartyType.setContacts(keContactsType);
                        }
                        
                        // set party identifier from DB
                        if (null != partyRole && null != csiBuilderVO.getCompanyVO()
                                && null != csiBuilderVO.getCompanyVO().get(partyRole)) {
                            PIPartyIdentifierType kePartyIdentifierType = new PIPartyIdentifierType();
                           //setting the type and value of party identifier 
                            if (!StringUtils.isBlank(csiBuilderVO.getCompanyVO().get(partyRole).getEsCompanyId())) {
                                kePartyIdentifierType.setType(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID);
                                kePartyIdentifierType.setValue(csiBuilderVO.getCompanyVO().get(partyRole)
                                        .getEsCompanyId());
                                kesiHdrPartyType.setPartyIdentifier(kePartyIdentifierType);
                                //set the company id to fetch alias id
                                if(partyRole.equalsIgnoreCase("requestor")){
                                    companyId = Integer.valueOf(csiBuilderVO.getCompanyVO().get(partyRole)
                                        .getEsCompanyId());
                                }
                            }
                        }
                        
                        // set regulatory identifiers
                        if (checkListIsEmpty(partyType.getPartyReferences())
                                && null != partyType.getPartyReferences().get(0)) {
                            PISIRegulatoryIdentifiersType kesiRegulatoryIdentifiersType =
                                    buildPISIRegulatoryIdentifiersType(partyType.getPartyReferences().get(0));
                            if (null != kesiRegulatoryIdentifiersType) {
                                kesiHdrPartyType.setRegulatoryIdentifiers(kesiRegulatoryIdentifiersType);
                            }
                        }
                        
                        // set requested documents
                        if (checkListIsEmpty(content.getProperties()) && null != content.getProperties().get(0)
                                && checkListIsEmpty(content.getProperties().get(0).getRequestedDocuments())
                                && null != content.getProperties().get(0).getRequestedDocuments().get(0)) {
                            PIRequestedDocumentsType keRequestedDocumentsType =
                                    buildPIRequestedDocumentsType(content.getProperties().get(0)
                                            .getRequestedDocuments().get(0), partyRole);
                            if (checkListIsEmpty(keRequestedDocumentsType.getDocument())) {
                                kesiHdrPartyType.setRequestedDocuments(keRequestedDocumentsType);
                            }
                        }
                        
                        // set party name
                        if (checkListIsEmpty(partyType.getPartyName())) {
                            for (String name : partyType.getPartyName()) {
                                /*// up to 2 occurrences
                                if (kesiHdrPartyType.getPartyName().size() >= 2) {
                                    break;
                                }*/
                                if (!StringUtils.isBlank(name)) {
                                	//QC 20228 truncate exceeding 35 characters
                                    kesiHdrPartyType.getPartyName().add(CSIFeedUtil.subString(name, 35));
                                }
                            }
                        }
                        
                        kesiHdrPartiesType.getParty().add(kesiHdrPartyType);
                    } catch (Exception e) {
                        log.warn(e.getMessage());
                    }
                }
            }
        }
        return kesiHdrPartiesType;
    }
    
    /**
     * set PIRequestedDocumentsType object
     * @param requestedDocumentsType2
     * @return
     */
    public PIRequestedDocumentsType buildPIRequestedDocumentsType(RequestedDocumentsType requestedDocumentsType2, String partyRole) {

        PIRequestedDocumentsType requestedDocumentsType = new PIRequestedDocumentsType();
        PIDocumentType keDocumentType = null;
        String blStatus = null;
        String blType = null;
        
        for (DocumentType documentType : requestedDocumentsType2.getDocument()) {
            /*// up to 10 occurrences
            if (requestedDocumentsType.getDocument().size() >= 10) {
                break;
            }*/
            //Setting requested document to corresponding requestor company
            if (null != documentType && checkListIsEmpty(documentType.getRequestorCompany())
                    && null != documentType.getRequestorCompany().get(0)
                    && !StringUtils.isBlank(documentType.getRequestorCompany().get(0).getValue())
                    && documentType.getRequestorCompany().get(0).getValue().equals(partyRole)) {
                // null check done so that empty tags are eliminated
                if ((checkListIsEmpty(documentType.getBLStatus()) && !StringUtils.isBlank(documentType.getBLStatus()
                        .get(0)))
                        || (checkListIsEmpty(documentType.getBLType()) && !StringUtils.isBlank(documentType.getBLType()
                                .get(0)))
                        || (checkListIsEmpty(documentType.getHouseBillNumber()) && !StringUtils.isBlank(documentType
                                .getHouseBillNumber().get(0)))
                        || checkListIsEmpty(documentType.getQuantity())
                        && !StringUtils.isBlank(documentType.getQuantity().get(0))) {
                    
                    keDocumentType = new PIDocumentType();
                    // set the bill of lading status
                    if (checkListIsEmpty(documentType.getBLStatus())
                            && !StringUtils.isBlank(documentType.getBLStatus().get(0))) {
                        blStatus = documentType.getBLStatus().get(0);
                        // mapping NonFreighted to NotFreighted
                        if (CSIFeedConstants.NON_FREIGHT.equals(blStatus)) {
                            blStatus = CSIFeedConstants.NOT_FREIGHT;
                        }
                        try {
                            keDocumentType.setBLStatus(BillOfLadingStatusTypeValues.fromValue(blStatus));
                        } catch (Exception e) {
                            log.warn(e.getMessage());
                        }
                    }
                    // set bill of lading type
                    if (checkListIsEmpty(documentType.getBLType())
                            && !StringUtils.isBlank(documentType.getBLType().get(0))) {
                        blType = documentType.getBLType().get(0);
                        // mapping 'HouseBillOfLading' to 'HouseBill'
                        if (CSIFeedConstants.HOUSE_BL.equals(blType)) {
                            blType = CSIFeedConstants.HOUSE_BILL;
                        }
                        // mapping 'SeaWaybill' to 'SeaWayBill'
                        else if (CSIFeedConstants.SEA_WAY_BIL.equalsIgnoreCase(blType)) {
                            blType = CSIFeedConstants.SEA_WAY_BILL;
                        }
                        try {
                            keDocumentType.setBLType(BillOfLadingTypeValues.fromValue(
                                    blType));
                        } catch (Exception e) {
                            log.warn(e.getMessage());
                        }
                    }
                    // sets house bill number
                    if (checkListIsEmpty(documentType.getHouseBillNumber())
                            && !StringUtils.isBlank(documentType.getHouseBillNumber().get(0))) {
                        keDocumentType.setHouseBillNumber(documentType.getHouseBillNumber().get(0));
                    }
                    
                    // set quantity
                    if (checkListIsEmpty(documentType.getQuantity())
                            && !StringUtils.isBlank(documentType.getQuantity().get(0))) {
                        keDocumentType.setQuantity(Integer.parseInt(documentType.getQuantity().get(0)));
                    }
                    
                    requestedDocumentsType.getDocument().add(keDocumentType);
                }
            }
        }
        return requestedDocumentsType;
    }
    
    /**
     * set PISIRegulatoryIdentifiersType object
     * @param referencesType
     * @return
     */
    public PISIRegulatoryIdentifiersType buildPISIRegulatoryIdentifiersType(ReferencesType referencesType) {

        PISIRegulatoryIdentifiersType kesiRegulatoryIdentifiersType = null;
        PISIRegulatoryIdentifierType kesiRegulatoryIdentifierType = new PISIRegulatoryIdentifierType();
        // set type
        if (checkListIsEmpty(referencesType.getReference()) && null != referencesType.getReference().get(0)
                && !StringUtils.isBlank(referencesType.getReference().get(0).getType())
                && !StringUtils.isBlank(referencesType.getReference().get(0).getValue())) {
            // Mapping 'GovtAssignedIdentifier' to 'TaxIDNumber'
            String type = referencesType.getReference().get(0).getType();
            if (CSIFeedConstants.GOVT_ASSGND_IDNTIFIER.equals(type)) {
                type = CSIFeedConstants.TAX_ID_NO;
            }
            try {
                PISIRegulatoryIdTypeValues regType = PISIRegulatoryIdTypeValues.fromValue(type);
                kesiRegulatoryIdentifiersType = new PISIRegulatoryIdentifiersType();
                kesiRegulatoryIdentifierType.setType(regType);
                
                // set value
               kesiRegulatoryIdentifierType.setValue(referencesType.getReference().get(0).getValue());
               
               kesiRegulatoryIdentifiersType.setRegulatoryIdentifier(kesiRegulatoryIdentifierType);
            } catch (Exception e) {
                log.warn(e.getMessage());
            }
        }
        return kesiRegulatoryIdentifiersType;
    }
    
    /**
     * set PIPartyIdentifierType object
     * @param partyIdentifierType
     * @return
     */
    public PIPartyIdentifierType buildPIPartyIdentifierType(PartyIdentifierType partyIdentifierType) {

        PIPartyIdentifierType kePartyIdentifierType = null;
        // sets type
        if (!StringUtils.isBlank(partyIdentifierType.getType())) {
            // Mapping Partner Alias to INTTRA Company ID
            String type = partyIdentifierType.getType();
            if (CSIFeedConstants.PARTNERALIAS.equals(type)) {
                type = CSIFeedConstants.INTTRACMPNYID;
            }
            kePartyIdentifierType = new PIPartyIdentifierType();
            kePartyIdentifierType.setType(PIPartyIdentifierTypeValues.fromValue(type));
            
            // set value
            if (!StringUtils.isBlank(partyIdentifierType.getValue())) {
                kePartyIdentifierType.setValue(partyIdentifierType.getValue());
            }
        }
        return kePartyIdentifierType;
    }
    
    /**
     * set PIContactsType object
     * @param contact
     * @return
     * @throws Exception
     */
    public PIContactsType buildPIContactsType(List<ContactType> contact) throws Exception {

        PIContactsType keContactsType = new PIContactsType();
        PIContactType keContactType = null;
        for (ContactType contactType : contact) {
            /*// up to 9 occurrences
            if (keContactsType.getContact().size() >= 9) {
                break;
            }*/
            
            // sets contact type
            try {
                if (!StringUtils.isBlank(contactType.getType())) {
                    PIContactTypeValues type =PIContactTypeValues.fromValue(
                                    ContactTypeValues.fromValue(contactType.getType()));
                    keContactType = new PIContactType();
                    keContactType.setType(type);
                    
                    // set contact name
                    if (checkListIsEmpty(contactType.getName()) && !StringUtils.isBlank(contactType.getName().get(0))) {
                        keContactType.setName(contactType.getName().get(0));
                    }
                    
                    // set communication details
                    if (checkListIsEmpty(contactType.getCommunicationDetails())) {
                        PICommunicationDetailsType communicationDetailsType =
                                buildPICommunicationDetailsType(contactType.getCommunicationDetails().get(0));
                        if (null != communicationDetailsType) {
                            keContactType.setCommunicationDetails(communicationDetailsType);
                        }
                    }
                    keContactsType.getContact().add(keContactType);
                }
            } catch (Exception e) {
                log.warn(e.getMessage());
            }
            
        }
        return keContactsType;
    }
    
    /**
     * set PICommunicationDetailsType object
     * @param communicationDetailsType
     * @return
     */
    public PICommunicationDetailsType buildPICommunicationDetailsType(CommunicationDetailsType communicationDetailsType) {

        PICommunicationDetailsType keCommunicationDetailsType = null;
        // set email
        for (String email : communicationDetailsType.getEmail()) {
            /*// up to 9 occurrences
            if (null !=keCommunicationDetailsType && keCommunicationDetailsType.getEmail().size() >= 9) {
                break;
            }*/
            if (!StringUtils.isBlank(email)) {
                keCommunicationDetailsType = getObject(PICommunicationDetailsType.class, keCommunicationDetailsType);
                keCommunicationDetailsType.getEmail().add(email);
            }
        }
        // set fax
        for (String fax : communicationDetailsType.getFax()) {
            /*// up to 9 occurrences
            if (null != keCommunicationDetailsType && keCommunicationDetailsType.getFax().size() >= 9) {
                break;
            }*/
            if (!StringUtils.isBlank(fax)) {
                keCommunicationDetailsType = getObject(PICommunicationDetailsType.class, keCommunicationDetailsType);
                keCommunicationDetailsType.getFax().add(fax);
            }
        }
        // set phone
        for (String phone : communicationDetailsType.getPhone()) {
            /*// up to 9 occurrences
            if (null != keCommunicationDetailsType && keCommunicationDetailsType.getPhone().size() >= 9) {
                break;
            }*/
            if (!StringUtils.isBlank(phone)) {
                keCommunicationDetailsType = getObject(PICommunicationDetailsType.class, keCommunicationDetailsType);
                keCommunicationDetailsType.getPhone().add(phone);
            }
        }
        return keCommunicationDetailsType;
    }
    
    /**
     * set PIAddressType object
     * @param addressType
     * @return
     * @throws Exception
     */
    public PIAddressType buildAddressType(List<AddressType> addressType, String partyRole) throws Exception {

        PIAddressType keAddressType = null;
        
        // set structured address
        if (checkListIsEmpty(addressType) && null != addressType.get(0)) {
            if (checkListIsEmpty(addressType.get(0).getStructuredAddress())
                    && null != addressType.get(0).getStructuredAddress().get(0)) {
                PISIStructuredAddressType kesiStructuredAddressType =
                        buildPISIStructuredAddressType(addressType.get(0).getStructuredAddress().get(0));
                if (null != kesiStructuredAddressType) {
                    keAddressType = getObject(PIAddressType.class, keAddressType);
                    keAddressType.setStructuredAddress(kesiStructuredAddressType);
                }
            }
            // set unstructured address
            if (checkListIsEmpty(addressType.get(0).getUnstructuredAddress())) {
                PISIUnstructuredAddressType kesiUnstructuredAddressType =
                        buildPISIUnstructuredAddressType(addressType.get(0).getUnstructuredAddress(), partyRole);
                if (null != kesiUnstructuredAddressType) {
                    keAddressType = getObject(PIAddressType.class, keAddressType);
                    keAddressType.setUnstructuredAddress(kesiUnstructuredAddressType);
                }
            }
        }
        return keAddressType;
    }
    
    /**
     * set PISIStructuredAddressType object
     * @param structuredAddressType
     * @return
     * @throws Exception
     */
    public PISIStructuredAddressType buildPISIStructuredAddressType(StructuredAddressType structuredAddressType)
            throws Exception {

        PISIStructuredAddressType kesiStructuredAddressType = null;
        // set city
        if (checkListIsEmpty(structuredAddressType.getCity())
                && !StringUtils.isBlank(structuredAddressType.getCity().get(0))) {
            kesiStructuredAddressType = getObject(PISIStructuredAddressType.class, kesiStructuredAddressType);
            kesiStructuredAddressType.setCity(structuredAddressType.getCity().get(0).substring(0,
                    Math.min(35, structuredAddressType.getCity().get(0).length())));
        }
        // set country code type
        if (checkListIsEmpty(structuredAddressType.getCountryCode())
                && null != structuredAddressType.getCountryCode().get(0)) {
            PICountryCodeType keCountryCodeType = buildCountryCodeType(structuredAddressType.getCountryCode().get(0));
            if (null != keCountryCodeType) {
                kesiStructuredAddressType = getObject(PISIStructuredAddressType.class, kesiStructuredAddressType);
                kesiStructuredAddressType.setCountry(keCountryCodeType);
            }
        }
        
        // set postal code
        if (checkListIsEmpty(structuredAddressType.getPostalCode())
                && !StringUtils.isBlank(structuredAddressType.getPostalCode().get(0))) {
            kesiStructuredAddressType = getObject(PISIStructuredAddressType.class, kesiStructuredAddressType);
            kesiStructuredAddressType.setPostalCode(structuredAddressType.getPostalCode().get(0).substring(0,
                    Math.min(17, structuredAddressType.getPostalCode().get(0).length())));
        }
        // set state
        if (checkListIsEmpty(structuredAddressType.getState()) && null != structuredAddressType.getState().get(0)) {
            kesiStructuredAddressType = getObject(PISIStructuredAddressType.class, kesiStructuredAddressType);
            kesiStructuredAddressType.setState(structuredAddressType.getState().get(0));
        }
        //set street
        if(checkListIsEmpty(structuredAddressType.getStreet())){
            for (String street : structuredAddressType.getStreet()) {
                // up to 2 occurrences
                if (kesiStructuredAddressType.getStreet().size() >= 2) {
                    break;
                }
                if (!StringUtils.isBlank(street)) {
                    kesiStructuredAddressType = getObject(PISIStructuredAddressType.class, kesiStructuredAddressType);
                    kesiStructuredAddressType.getStreet().add(street);
                }
            }
        }
        return kesiStructuredAddressType;
    }
    
    /**
     * set PISIUnstructuredAddressType object
     * @param listAddressType
     * @param partyRole 
     * @return
     */
    public PISIUnstructuredAddressType buildPISIUnstructuredAddressType(List<UnstructuredAddressType> listAddressType, String partyRole) {

        PISIUnstructuredAddressType kesiUnstructuredAddressType = null;
        // sets unstructured address
        if (checkListIsEmpty(listAddressType)) {
            List<String> addressLine = new ArrayList<String>();
            for (UnstructuredAddressType unstructuredAddressType : listAddressType) {
                //iterates over multiple lines in the address
                for (String unstrctrdAddress : unstructuredAddressType.getAddressLine()) {
                    if (!StringUtils.isBlank(unstrctrdAddress)) {
                        kesiUnstructuredAddressType =
                                getObject(PISIUnstructuredAddressType.class, kesiUnstructuredAddressType);
                        
                        try {
                            CStringUtil.breakString(unstrctrdAddress, addressLine, 0,
                                    35, CStringUtil.NBreakStringOption.FirstNewline,
                                    CStringUtil.NBreakStringOption.LastWhitespace,
                                    CStringUtil.NBreakStringOption.RightTrimInline);
                        } catch (EException e) {
                            log.warn(e.getMessage());
                        }
                    }
                }
            }
            //Setting upto 4 lines of address line when party role is requestor
            if (null != kesiUnstructuredAddressType) {
                for (String addrssLne : addressLine) {
                    if (null != partyRole && "Requestor".equalsIgnoreCase(partyRole)) {
                        if (kesiUnstructuredAddressType.getAddressLine().size() >= 4) {
                            break;
                        }
                    }
                    kesiUnstructuredAddressType.getAddressLine().add(addrssLne);
                }
            }
        }
        return kesiUnstructuredAddressType;
    }
    
    /**
     * set PICountryCodeType object
     * @param countryCodeType
     * @return
     * @throws Exception
     */
    public PICountryCodeType buildCountryCodeType(CountryCodeType countryCodeType) {

        PICountryCodeType keCountryCodeType = null;
        // set type and value
        if (!StringUtils.isBlank(countryCodeType.getValue())) {
            keCountryCodeType = new PICountryCodeType();
            keCountryCodeType.setType(PICountryCodeTypeValues.ISO);
            keCountryCodeType.setValue(countryCodeType.getValue());
        }
        return keCountryCodeType;
    }
    
    public PISIHdrReferencesType buildPISIHdrReferencesType(ReferencesType referencesType) {

        PISIHdrReferencesType kesiHdrReferencesType = new PISIHdrReferencesType();
        PISIHdrReferenceType kesiHdrReferenceType = null;
        for (ReferenceType referenceType : referencesType.getReference()) {
            /*// up to 999 occurrences
            if (kesiHdrReferencesType.getReference().size() > 999) {
                break;
            }*/
            
            // set reference type
            if (!StringUtils.isBlank(referenceType.getType()) && !StringUtils.isBlank(referenceType.getValue())) {
                // Mapping 'ConsigneeReferenceNumber' to 'ConsigneeOrderNumber'
                String refType = referenceType.getType();
                if (CSIFeedConstants.CONS_REFERNCE_NO.equals(refType)) {
                    refType = CSIFeedConstants.CONS_ORDER_NO;
                }
                // Mapping 'ExportRegistryNumber' to 'ExportReferenceNumber'
                else if (CSIFeedConstants.EXPRT_REG_NO.equals(refType)) {
                    refType = CSIFeedConstants.EXPRT_REF_NO;
                }
                kesiHdrReferenceType = new PISIHdrReferenceType();
                kesiHdrReferenceType.setType(PISIHdrReferenceTypeValues.fromValue(ReferenceTypeValues.fromValue(refType)));
                String referenceTypeEnum =
                        PISIHdrReferenceTypeValues
                                .valueOf(
                                        PISIHdrReferenceTypeValues.fromValue(ReferenceTypeValues.fromValue(refType))
                                                .toString()).toString();
                
                // ISSUE and EXPIRY dates are set for reference types
                // LETTER_OF_CREDIT_NUMBER or EXPORT_LICENSE_NUMBER
                if (CSIFeedConstants.EXPORT_LICENSE_NUMBER.equals(referenceTypeEnum)
                        || CSIFeedConstants.LETTER_OF_CREDIT_NUMBER.equals(referenceTypeEnum)) {
                    // set date format
                    if (null != referenceType.getIssueDateFormat()) {
                        kesiHdrReferenceType.setDateFormat(PIDateFormatValues.valueOf(referenceType
                                .getIssueDateFormat()));
                    }
                    // set expiry date
                    if (!StringUtils.isBlank(referenceType.getExpiryDate())) {
                        kesiHdrReferenceType.setExpiryDate(referenceType.getExpiryDate());
                    }
                    // set issue date
                    if (!StringUtils.isBlank(referenceType.getIssueDate())) {
                        kesiHdrReferenceType.setIssueDate(referenceType.getIssueDate());
                    }
                }
                // set reference type value
                kesiHdrReferenceType.setValue(referenceType.getValue());
                
                kesiHdrReferencesType.getReference().add(kesiHdrReferenceType);
            }
        }
        return kesiHdrReferencesType;
    }
    
    /**
     * set PISIPropertiesType object
     * @param propertiesType
     * @return
     * @throws Exception
     */
    public PISIPropertiesType buildProperties(PropertiesType propertiesType, CSIBuilderVO csiBuilderVO)
            throws Exception {

        PISIPropertiesType kesiPropertiesType = null;
        kesiPropertiesType = new PISIPropertiesType();
        // set SI Type, value is taken from DB
        if (null != csiBuilderVO && null != csiBuilderVO.getDetailsVO()
                && !StringUtils.isBlank(csiBuilderVO.getDetailsVO().getSiType())) {
            try {
                kesiPropertiesType.setSIType(SITypeValues.fromValue(csiBuilderVO.getDetailsVO().getSiType()));
            } catch (Exception e) {
                log.warn(e.getMessage());
            }
        }else {
            //checks for house bill number, if present then SIType is HouseBill else DirectShipment
            boolean houseBillFlag = false;
            if(null != propertiesType && checkListIsEmpty(propertiesType.getRequestedDocuments())){
                for (RequestedDocumentsType requestedDocumentsType : propertiesType.getRequestedDocuments()) {
                    for (DocumentType docType : requestedDocumentsType.getDocument()) {
                        if (checkListIsEmpty(docType.getHouseBillNumber())
                                && !StringUtils.isBlank(docType.getHouseBillNumber().get(0))) {
                            houseBillFlag = true;
                            break;
                        }
                    }
                    if(houseBillFlag){
                       break; 
                    }
                }
            }
            if(houseBillFlag){
                kesiPropertiesType.setSIType(SITypeValues.HOUSE_BILL);
            }else {
                kesiPropertiesType.setSIType(SITypeValues.DIRECT_SHIPMENT);
            }
            
        }
        
        /* setting SITransactionIdentifier */
        // VALUE FROM DB
        PITransactionIdentifiersType keTransactionIdentifiersType = null;
        PITransactionIdentifiersType keTransactionCurrentVersionType = null;
        /* setting Inttra Reference type and value */
        if (null != csiBuilderVO && null != csiBuilderVO.getDetailsVO()
                && !StringUtils.isBlank(csiBuilderVO.getDetailsVO().getOriginalSIId())) {
            keTransactionIdentifiersType = new PITransactionIdentifiersType();
            keTransactionIdentifiersType.setValue(csiBuilderVO.getDetailsVO().getOriginalSIId());
            keTransactionIdentifiersType.setType(PITransactionIdentifierTypeValues.INTTRA_REFERENCE);
            kesiPropertiesType.getSITransactionIdentifiers().add(keTransactionIdentifiersType);
        }
        /* setting Current version identifier type and value */
        if (null != csiBuilderVO && !StringUtils.isBlank(csiBuilderVO.getSid())) {
        	keTransactionCurrentVersionType = new PITransactionIdentifiersType();
        	keTransactionCurrentVersionType.setValue(csiBuilderVO.getSid());
        	keTransactionCurrentVersionType.setType(PITransactionIdentifierTypeValues.CURRENT_VERSION_IDENTIFIER);
            kesiPropertiesType.getSITransactionIdentifiers().add(keTransactionCurrentVersionType);
        }
        
        // set transaction sequence number, value obtained from DB
        if (null != csiBuilderVO && null != csiBuilderVO.getDetailsVO()
                && !StringUtils.isBlank(csiBuilderVO.getDetailsVO().getTransactionSeq())) {
            kesiPropertiesType.setSITransactionSequence(Integer.parseInt(csiBuilderVO.getDetailsVO()
                    .getTransactionSeq()));
        }
        // sets the SI transaction state
        try {
            if (checkListIsEmpty(propertiesType.getMessageStatus()) && null != propertiesType.getMessageStatus().get(0)) {
                String propertyType = propertiesType.getMessageStatus().get(0);
                // Mapping "Original" and "SIOriginal" to "SIOriginal"
                if (CSIFeedConstants.ORIGINAL.equals(propertyType) || CSIFeedConstants.SIORIGINAL.equals(propertyType) ) {
                    kesiPropertiesType.setSITransactionState(PISIMessageStateTypeValues.SI_ORIGINAL);
                }
                // Map "Replace" and "SIReplace" to "SIReplace"
                else if (CSIFeedConstants.REPLACE.equals(propertyType)|| CSIFeedConstants.SIREPLACE.equals(propertyType)) {
                    kesiPropertiesType.setSITransactionState(PISIMessageStateTypeValues.SI_REPLACE);
                }
            }
        } catch (Exception e) {
            log.warn(e.getMessage());
        }
        
        // sets the document version
        if (null != propertiesType
                &&checkListIsEmpty(propertiesType.getDocumentVersion())
                && !StringUtils.isBlank(propertiesType.getDocumentVersion().get(0))) {
            kesiPropertiesType.setSIDocumentVersion(propertiesType.getDocumentVersion().get(0));
        }
        
        /*
         * set transaction date CREATION AND MESSAGE, value obtained from DB
         */
        // SETTING CREATION DATE- TYPE , VALUE, FORMAT
        PIHdrDateDetailsType keHdrDateDetailsType = new PIHdrDateDetailsType();
        if (null != csiBuilderVO && null != csiBuilderVO.getDetailsVO()) {
			if (!StringUtils.isBlank(csiBuilderVO.getDetailsVO()
					.getCreationDate())) {
				String creationDate = csiBuilderVO.getDetailsVO()
						.getCreationDate().toString();
				if (null != creationDate) {
					keHdrDateDetailsType.setValue(creationDate);
					try {
						keHdrDateDetailsType
								.setFormat(PIDateFormatValues.CCYYMMDDHHMMSS);
						keHdrDateDetailsType
								.setType(PISIHdrDateTypeValues.CREATION_DATE);
					} catch (Exception e) {
						log.warn(e.getMessage());
					}

					kesiPropertiesType.getSITransactionDate().add(
							keHdrDateDetailsType);
				}
			}
            
            // SETTING MESSAGE DATE- TYPE , VALUE, FORMAT
			keHdrDateDetailsType = new PIHdrDateDetailsType();
			if (!StringUtils.isBlank(csiBuilderVO.getDetailsVO()
					.getMessageDate())) {
				String messageDate = csiBuilderVO.getDetailsVO()
						.getMessageDate().toString();
				if (null != messageDate) {
					keHdrDateDetailsType.setValue(messageDate);
					try {
						keHdrDateDetailsType
								.setFormat(PIDateFormatValues.CCYYMMDDHHMMSS);
						keHdrDateDetailsType
								.setType(PISIHdrDateTypeValues.MESSAGE_DATE);
					} catch (Exception e) {
						log.warn(e.getMessage());
					}

					kesiPropertiesType.getSITransactionDate().add(
							keHdrDateDetailsType);
				}
			}
		}
        
        // sets the comments
        if (checkListIsEmpty(propertiesType.getSIComments())
                && checkComments(propertiesType.getSIComments().toString())) {
            kesiPropertiesType.setComments(buildComments(propertiesType.getSIComments()));
        }
        
        // sets the control totals
        if (checkListIsEmpty(propertiesType.getControlTotals()) && null != propertiesType.getControlTotals().get(0)) {
            PIControlTotalsType keControlTotalsType =
                    buildPIControlTotalsType(propertiesType.getControlTotals().get(0));
            if (null != keControlTotalsType)
                kesiPropertiesType.setControlTotals(keControlTotalsType);
        }
        
        // sets the move type
        if (checkListIsEmpty(propertiesType.getMoveType()) && !StringUtils.isBlank(propertiesType.getMoveType().get(0))) {
            try {
                kesiPropertiesType.setMoveType(MoveTypeValues.fromValue(propertiesType.getMoveType().get(0)));
            } catch (Exception e) {
                log.warn(e.getMessage());
            }
        }
        
        // sets the service type
        if (checkListIsEmpty(propertiesType.getServiceType())
                && !StringUtils.isBlank(propertiesType.getServiceType().get(0))) {
            kesiPropertiesType.setServiceType(PISIServiceTypeValues.valueOf(propertiesType.getServiceType().get(0)));
        }
        
        // sets the location
        if (checkListIsEmpty(propertiesType.getLocationDate())) {
            PISIHdrLocationsType kesiHdrLocationsType = buildPISIHdrLocationsType(propertiesType.getLocationDate(), csiBuilderVO);
            if(null != kesiHdrLocationsType && checkListIsEmpty(kesiHdrLocationsType.getLocationDetails())){
                kesiPropertiesType.setLocations(kesiHdrLocationsType);
            }
        }
        
        // set charges
        if (checkListIsEmpty(propertiesType.getCharges()) && null != propertiesType.getCharges().get(0)) {
            Charges charges = buildCharges(propertiesType.getCharges().get(0), csiBuilderVO);
            if(checkListIsEmpty(charges.getCharge())){
                kesiPropertiesType.setCharges(charges);
            }
        }
        
        // set amounts
        if (checkListIsEmpty(propertiesType.getShipmentDeclaredValue())
                && null != propertiesType.getShipmentDeclaredValue().get(0)) {
            PIAmountsType keAmountsType = buildPIAmountsType(propertiesType.getShipmentDeclaredValue().get(0));
            if(null != keAmountsType){
                kesiPropertiesType.setAmounts(keAmountsType);
            }
        }
        
        // sets compliance details
        if (checkListIsEmpty(propertiesType.getManifestFilingStatus())) {
            kesiPropertiesType.setComplianceDetails(buildPIComplianceDetailsType(propertiesType
                    .getManifestFilingStatus()));
        }
        
        // sets bill of lading clause
        if (checkListIsEmpty(propertiesType.getBillofLadingClauses())
                && checkListIsEmpty(propertiesType.getBillofLadingClauses().get(0).getClause())) {
            PISIPropertiesType.BLClauses clauses = buildBillOfLadingClause(propertiesType.getBillofLadingClauses().get(0).getClause(), csiBuilderVO);
            if (checkListIsEmpty(clauses.getClause())) {
                kesiPropertiesType.setBLClauses(clauses);
            }
        }
        
        return kesiPropertiesType;
    }
    
    /**
     * build BLClauses object
     * @param listClauseType
     * @param csiBuilderVO 
     * @return
     * @throws Exception 
     */
    public PISIPropertiesType.BLClauses buildBillOfLadingClause(List<ClauseType> listClauseType, CSIBuilderVO csiBuilderVO) throws Exception {

        PISIPropertiesType.BLClauses clauses = new PISIPropertiesType.BLClauses();
        
        for (ClauseType clauseType : listClauseType) {
            PISIBLClauseType kesiblClauseType = null;
            /*// up to 99 occurrences
            if (clauses.getClause().size() >= 99) {
                break;
            }*/
            // null & empty check done so that empty tags are not created
            if (!StringUtils.isBlank(clauseType.getType()) || !StringUtils.isBlank(clauseType.getValue())) {
                kesiblClauseType = new PISIBLClauseType();
                
                // sets type and value
                if (!StringUtils.isBlank(clauseType.getType())) {
                    kesiblClauseType.setType(clauseType.getType());
                }
                if (!StringUtils.isBlank(clauseType.getValue())) {
                    kesiblClauseType.setValue(clauseType.getValue().substring(0,
                            Math.min(512, clauseType.getValue().length())));
                }
                else if (!StringUtils.isBlank(clauseType.getType())) {
                    String clseType = clauseType.getType();
                    if (null != csiBuilderVO && null != csiBuilderVO.getBlClause()
                            && !StringUtils.isBlank(csiBuilderVO.getBlClause().get(clseType))) {
                        
                        kesiblClauseType.setValue(csiBuilderVO.getBlClause().get(clseType)
                                .substring(0, Math.min(512, csiBuilderVO.getBlClause().get(clseType).length())));
                    }else {
                        throw new Exception("unable to resolve clause description");
                    }
                    
                }
                
                clauses.getClause().add(kesiblClauseType);
            }
        }
        return clauses;
    }
    
    /**
     * build PIComplianceDetailsType object
     * @param manifestFilingStatus
     * @return
     */
    public PIComplianceDetailsType buildPIComplianceDetailsType(List<ManifestFilingStatusType> manifestFilingStatus) {

        PIComplianceDetailsType keComplianceDetailsType = new PIComplianceDetailsType();
        PISIManifestFilingStatusType kesiManifestFilingStatusType = null;
        
        for (ManifestFilingStatusType filingStatusType : manifestFilingStatus) {
           /* // up to 3 occurrences
            if (keComplianceDetailsType.getManifestFilingStatus().size() >= 3) {
                break;
            }*/
            kesiManifestFilingStatusType = new PISIManifestFilingStatusType();
            // sets filer
            if (checkListIsEmpty(filingStatusType.getFiler())
                    && !StringUtils.isBlank(filingStatusType.getFiler().get(0))) {
                kesiManifestFilingStatusType.setFiler(ManifestFilerTypeValues.fromValue(filingStatusType.getFiler().get(0)));
            }
            // sets filer id
            if (checkListIsEmpty(filingStatusType.getFilerID())
                    && !StringUtils.isBlank(filingStatusType.getFilerID().get(0))) {
                kesiManifestFilingStatusType.setFilerID(filingStatusType.getFilerID().get(0));
            }
            
            PICountryCodeType keCountryCodeType = new PICountryCodeType();
            // set filer country code type
            if (checkListIsEmpty(filingStatusType.getFilingCountryCode())
                    && !StringUtils.isBlank(filingStatusType.getFilingCountryCode().get(0).getType())) {
                keCountryCodeType.setType(PICountryCodeTypeValues.valueOf(filingStatusType.getFilingCountryCode()
                        .get(0).getType()));
            }
            // set value
            if (checkListIsEmpty(filingStatusType.getFilingCountryCode())
                    && !StringUtils.isBlank(filingStatusType.getFilingCountryCode().get(0).getValue())) {
                keCountryCodeType.setValue(filingStatusType.getFilingCountryCode().get(0).getValue());
            }
            
            kesiManifestFilingStatusType.setFilingCountry(keCountryCodeType);
            
            keComplianceDetailsType.getManifestFilingStatus().add(kesiManifestFilingStatusType);
        }
        return keComplianceDetailsType;
    }
    
    /**
     * build PIAmountsType object
     * @param amountType
     * @return
     */
    public PIAmountsType buildPIAmountsType(AmountType amountType) throws NumberFormatException{

        PIAmountsType keAmountsType = null;
        
        if (!StringUtils.isBlank(amountType.getCurrency())) {
            keAmountsType = new PIAmountsType();
            PISIAmountType kesiAmountType = new PISIAmountType();
            PICurrencyCodeType keCurrencyCodeType = new PICurrencyCodeType();
            // set currency code
            keCurrencyCodeType.setType(CurrencyCodeTypeValues.ISO);
            // set value
            keCurrencyCodeType.setValue(amountType.getCurrency());
            // set currency
            kesiAmountType.setCurrency(keCurrencyCodeType);
            
            // set amount type
            kesiAmountType.setType(PISIAmountTypeValues.SHIPMENT_DECLARED_VALUE);
            if (!StringUtils.isBlank(amountType.getValue())) {
            	// QC 20123 - round amount value to 2 precision
            	BigDecimal amount = new BigDecimal(amountType.getValue().trim());
                kesiAmountType.setValue(amount.setScale(2, BigDecimal.ROUND_HALF_UP));
            }
            // set amount
            keAmountsType.setAmount(kesiAmountType);
        }
        
        return keAmountsType;
    }
    
    /**
     * build Charges object
     * @param chargesType
     * @param csiBuilderVO
     * @return
     */
    public Charges buildCharges(ChargesType chargesType, CSIBuilderVO csiBuilderVO) {

        Charges charges = new Charges();
        PISIChargeType kesiChargeType = null;
        
        for (com.inttra.mercury.common.schema.sivalidate.v1.ChargeType chargeType : chargesType.getCharge()) {
           /* // up to 6 occurrences
            if (charges.getCharge().size() >= 6) {
                break;
            }*/
            
            // set charge type
            String chrgeType = null;
            if (checkListIsEmpty(chargeType.getChargeType()) && !StringUtils.isBlank(chargeType.getChargeType().get(0))) {
                
                chrgeType = chargeType.getChargeType().get(0);
                //Setting the charge type and payment term
                if (null != chrgeType && null != csiBuilderVO && null != csiBuilderVO.getPaymentTerm()
                        && !StringUtils.isBlank(csiBuilderVO.getPaymentTerm().get(chrgeType))) {
                    
                    kesiChargeType = new PISIChargeType();
                    
                    // Mapping "DestinationTerminalHandling" to
                    // "DestinationTerminalHandling"
                    if (CSIFeedConstants.DESTINATIONTERMINALHANDLING.equals(chrgeType)) {
                        kesiChargeType.setChargeType(PIChargeTypeValues.DESTINATION_TERMINAL_HANDLING);
                    }
                    // Mapping "DestinationHaulage" to "DestinationHaulage"
                    else if (CSIFeedConstants.DESTINATIONHAULAGE.equals(chrgeType)) {
                        kesiChargeType.setChargeType(PIChargeTypeValues.DESTINATION_HAULAGE);
                    }
                    // Mapping "OceanFreight" to "OceanFreight"
                    else if (CSIFeedConstants.OCEANFREIGHT.equals(chrgeType)) {
                        kesiChargeType.setChargeType(PIChargeTypeValues.OCEAN_FREIGHT);
                    }
                    // Mapping "OriginTerminalHandling" to
                    // "OriginTerminalHandling"
                    else if (CSIFeedConstants.ORIGINTERMINALHANDLING.equals(chrgeType)) {
                        kesiChargeType.setChargeType(PIChargeTypeValues.ORIGIN_TERMINAL_HANDLING);
                    }
                    // Mapping "OriginHaulage" to "OriginHaulage"
                    else if (CSIFeedConstants.ORIGINHAULAGE.equals(chrgeType)) {
                        kesiChargeType.setChargeType(PIChargeTypeValues.ORIGIN_HAULAGE);
                    }
                    // Mapping "AllCharges" to "AllCharges"
                    else if (CSIFeedConstants.ALLCHARGES.equals(chrgeType)) {
                        kesiChargeType.setChargeType(PIChargeTypeValues.ALL_CHARGES);
                    }
                    // Mapping "Additional" to "Additional"
                    else if (CSIFeedConstants.ADDITIONAL.equals(chrgeType)) {
                        kesiChargeType.setChargeType(PIChargeTypeValues.ADDITIONAL);
                    }
                    
                    // set payment term
                    String paymentType = csiBuilderVO.getPaymentTerm().get(chrgeType);
                    // Mapping 'Collect' to 'Collect'
                    if (CSIFeedConstants.COLLECT.equals(paymentType)) {
                        kesiChargeType.setPaymentTerm(PaymentTermValues.COLLECT);
                    }
                    // Mapping 'Prepaid' to 'Prepaid'
                    if (CSIFeedConstants.PREPAID.equals(paymentType)) {
                        kesiChargeType.setPaymentTerm(PaymentTermValues.PREPAID);
                    }
                    // mapping PayableElsewhere
                    if (CSIFeedConstants.PAYABLEELSEWHERE.equals(paymentType)) {
                        kesiChargeType.setPaymentTerm(PaymentTermValues.PAYABLE_ELSEWHERE);
                    }
                    // mapping ThirdPartyToPay
                    if (CSIFeedConstants.THIRDPARTYTOPAY.equals(paymentType)) {
                        kesiChargeType.setPaymentTerm(PaymentTermValues.THIRD_PARTY_TO_PAY);
                    }
                    
                    charges.getCharge().add(kesiChargeType);
                }
            }
        }
        return charges;
    }
    
    /**
     * builds PISIHdrLocationsType object
     * @param listLocationType
     * @param csiBuilderVO
     * @return
     * @throws Exception
     */
    public PISIHdrLocationsType buildPISIHdrLocationsType(List<LocationDateType> listLocationType,
            CSIBuilderVO csiBuilderVO) throws Exception {

        PISIHdrLocationsType kesiHdrLocationsType = new PISIHdrLocationsType();
        PISIHdrLocationType kesiHdrLocationType = null;
        PIShortLocationType keShortLocationType = null;
        
        Map<String, CSILocationVO> csiLocationVOMap = null;
        try {
            if (null != csiBuilderVO && null != csiBuilderVO.getCsiLocationVO()) {
                csiLocationVOMap = csiBuilderVO.getCsiLocationVO();
            }
        } catch (Exception e) {
            log.warn(e.getMessage());
        }
        
        for (LocationDateType dateType : listLocationType) {
            /*// Up to 2 occurrences per Locations
            if (kesiHdrLocationsType.getLocationDetails().size() >= 2) {
                break;
            }*/
            
            if (checkListIsEmpty(dateType.getLocation())) {
                
                String locType = null;
                    if (checkListIsEmpty(dateType.getLocation()) && null != dateType.getLocation().get(0)
                            && !StringUtils.isBlank(dateType.getLocation().get(0).getType())) {
                        locType = dateType.getLocation().get(0).getType();
                        // Mapping 'PlaceofPayment' to 'PlaceOfPayment'
                        if (CSIFeedConstants.PLACEOFPAYMENT.equalsIgnoreCase(locType)) {
                            locType = CSIFeedConstants.PLACE_OF_PAYMENT;
                        }
                        // Mapping "BillofLadingReleaseOffice" to
                        // "BLReleaseOffice"
                        else if (CSIFeedConstants.BOL_RELEASE_OFC.equals(locType)
                                || CSIFeedConstants.BL_RELEASE_OFC.equals(locType)) {
                            locType = CSIFeedConstants.BL_RELEASE_OFC;
                        }else {
                            locType = null;
                        }
                    }
                if (null != locType) {
                    
                    kesiHdrLocationType = new PISIHdrLocationType();
                    //set location type
                    kesiHdrLocationType.setLocationType(PISIHdrLocationTypeValues.fromValue(LocationTypeValues.fromValue(locType)));
                    keShortLocationType = new PIShortLocationType();
                    
                    // sets the location city
                    String cityName = null;
                    if (checkListIsEmpty(dateType.getLocation().get(0).getLocationName())
                            && !StringUtils.isBlank(dateType.getLocation().get(0).getLocationName().get(0))) {
                        cityName = dateType.getLocation().get(0).getLocationName().get(0);
                        keShortLocationType.setCity(cityName);
                    }
                    
                    // sets the location country
                    if (checkListIsEmpty(dateType.getLocation().get(0).getCountryCode())
                            && !StringUtils.isBlank(dateType.getLocation().get(0).getCountryCode().get(0).getValue())) {
                        keShortLocationType
                                .setCountry(dateType.getLocation().get(0).getCountryCode().get(0).getValue());
                    }
                    String unloc = null;
                    // set the location identifier
                    if(checkListIsEmpty(dateType.getLocation().get(0).getLocationIdentifier())
                            && null != dateType.getLocation().get(0).getLocationIdentifier().get(0)
                            && !StringUtils.isBlank(dateType.getLocation().get(0).getLocationIdentifier().get(0)
                                    .getType())) {
                        PILocationIdentifierType keLocationIdentifierType = null;
                        String indntifier = dateType.getLocation().get(0).getLocationIdentifier().get(0).getType();
                        // if location identifier is UNLOC then set value from SIHarm
                        // payload and if identifier is partnerAlias set from DB
                        if(CSIFeedConstants.UNLOC.equalsIgnoreCase(indntifier)
                                && checkListIsEmpty(dateType.getLocation().get(0).getLocationIdentifier())
                                && null != dateType.getLocation().get(0).getLocationIdentifier().get(0)
                                && !StringUtils.isBlank(dateType.getLocation().get(0).getLocationIdentifier().get(0).getValue())){
                            keLocationIdentifierType = new PILocationIdentifierType();
                            unloc = dateType.getLocation().get(0).getLocationIdentifier().get(0).getValue();
                            keLocationIdentifierType.setValue(unloc);
                            keLocationIdentifierType.setType(PILocationIdentifierTypeValues.UNLOC); 
                        }
                        else if (CSIFeedConstants.PARTNERALIAS.equalsIgnoreCase(indntifier)
                                && !StringUtils.isBlank(dateType.getLocation().get(0).getLocationIdentifier().get(0)
                                        .getValue())) {
                            keLocationIdentifierType = new PILocationIdentifierType();
                            String alias = dateType.getLocation().get(0).getLocationIdentifier().get(0)
                            .getValue();
                            int uncode = 0;
                            try{
                            uncode= aliasService.getEntityId(alias, List.of(NAliasType.Geography, NAliasType.GeographyUIAlias), companyId,
                                            NEntityType.Organization);
                            }catch (EAliasNoDataFound e) {
                                log.warn(e.getMessage());
                                throw new Exception("Alias could not be resolved");
                            }catch(Exception e){
                                log.warn(e.getMessage());
                                throw new Exception("Alias could not be resolved");
                            }
                            
                            for(CSILocationVO csiLocationVO : csiLocationVOMap.values()){
                                if(uncode == Integer.valueOf(csiLocationVO.getEntityId())){
                                    unloc =  csiLocationVO.getCityUnCode();
                                    break;
                                }
                            }
                            
                            keLocationIdentifierType.setType(PILocationIdentifierTypeValues.UNLOC);
                            keLocationIdentifierType.setValue(unloc);
                            
                        }
                        if (null != keLocationIdentifierType) {
                            keShortLocationType.setLocationIdentifier(keLocationIdentifierType);
                        }
                    }
                    
                    // set location literal, value from DB
                    if (null != csiLocationVOMap && null != unloc && null != csiLocationVOMap.get(unloc)
                            && !StringUtils.isBlank(csiLocationVOMap.get(unloc).getLocationLiteral())) {
                        keShortLocationType.setLocationSystemLiteral(csiLocationVOMap.get(unloc)
                                .getLocationLiteral());
                    }
                    
                    kesiHdrLocationType.setLocation(keShortLocationType);
                    
                    // sets the location date
                    if (checkListIsEmpty(dateType.getDate())) {
                        PISIHdrLocDateDetailsType kesiHdrLocDateDetailsType = new PISIHdrLocDateDetailsType();
                        
                        if (!StringUtils.isBlank(dateType.getDate().get(0).getFormat())) {
                            kesiHdrLocDateDetailsType.setFormat(PIDateFormatValues.valueOf(dateType.getDate().get(0)
                                    .getFormat()));
                        }
                        
                        if (!StringUtils.isBlank(dateType.getDate().get(0).getType())) {
                            String locDateType = dateType.getDate().get(0).getType();
                            // Map 'BlReleaseDate' to 'BillOfLadingDate'
                            if (CSIFeedConstants.BL_REL_DATE.equalsIgnoreCase(locDateType)) {
                                locDateType = CSIFeedConstants.BL_DATE;
                            }
                            kesiHdrLocDateDetailsType.setType(PISIHdrLocDateTypeValues.fromValue(locDateType));
                        }
                        // set value
                        if (!StringUtils.isBlank(dateType.getDate().get(0).getValue())) {
                            kesiHdrLocDateDetailsType.setValue(dateType.getDate().get(0).getValue());
                        }
                        kesiHdrLocationType.setLocationDate(kesiHdrLocDateDetailsType);
                    }
                    kesiHdrLocationsType.getLocationDetails().add(kesiHdrLocationType);
                }
            }
            
        }
        return kesiHdrLocationsType;
    }
    
    /**
     * builds PIControlTotalsType object
     * @param controlTotalsType
     * @return
     */
    public PIControlTotalsType buildPIControlTotalsType(ControlTotalsType controlTotalsType) {

        PIControlTotalsType keControlTotalsType = null;
        // Sets the equipment count
        if (checkListIsEmpty(controlTotalsType.getTotalEquipmentCount())){
        	//QC 20197 - Set the equipment count if it is greater than 0
        	String equipmentCount = controlTotalsType.getTotalEquipmentCount().get(0);
            if(!StringUtils.isBlank(equipmentCount) && Long.valueOf(equipmentCount.trim()) > 0 ){
            	keControlTotalsType = getObject(PIControlTotalsType.class, keControlTotalsType);
            	keControlTotalsType.setTotalEquipmentCount(Long.valueOf(equipmentCount.trim()));
            }
        }
        // Sets the gross volume
        if (checkListIsEmpty(controlTotalsType.getTotalGrossVolume())
                && null != controlTotalsType.getTotalGrossVolume().get(0)) {
            PIVolumeType keVolumeType = buildPIVolumeType(controlTotalsType.getTotalGrossVolume().get(0));
            if(null != keVolumeType){
                keControlTotalsType = getObject(PIControlTotalsType.class, keControlTotalsType);
                keControlTotalsType.setTotalGrossVolume(keVolumeType);
            }
        }
        // Sets the gross weight
        if (checkListIsEmpty(controlTotalsType.getTotalGrossWeight())
                && null != controlTotalsType.getTotalGrossWeight().get(0)) {
            PIWeightType keWeightType = buildPIWeightType(controlTotalsType.getTotalGrossWeight().get(0));
            if(null != keWeightType){
                keControlTotalsType = getObject(PIControlTotalsType.class, keControlTotalsType);
                keControlTotalsType.setTotalGrossWeight(keWeightType);
            }
        }
        // Sets the total package count
        if (checkListIsEmpty(controlTotalsType.getTotalPackageCount())){
        	//QC 20197 - Set the package count if it is greater than 0
            String packageCount = controlTotalsType.getTotalPackageCount().get(0);   
        	if (!StringUtils.isBlank(packageCount) && Long.valueOf(packageCount.trim())> 0) {
        		keControlTotalsType = getObject(PIControlTotalsType.class, keControlTotalsType);
        		keControlTotalsType.setTotalPackageCount(Long.valueOf(packageCount.trim()));
        	}
        }
        
        return keControlTotalsType;
    }
    
    /**
     * builds Comments object
     * @param commentList
     * @return
     */
    public Comments buildComments(List<String> commentList) {

        Comments comments = new Comments();
        PISIHdrCommentType commentType = null;
        
        for (String commentStringList : commentList) {
            // Up to 99 occurrences
            /*if (comments.getComment().size() >= 99) {
                break;
            }*/
            int index = 0;
            while (index < commentStringList.length()) {
                /*// Up to 99 occurrences
                if (comments.getComment().size() >= 99) {
                    break;
                }*/
                commentType = new PISIHdrCommentType();
                commentType.setType(PISIHdrCommentTypeValues.GENERAL_COMMENTS);
                
                commentType.setValue(commentStringList.substring(index, Math.min(index + 512, commentStringList
                        .length())));
                index += 512;
                
                comments.getComment().add(commentType);
            }
        }
        return comments;
    }
    
    /**
     * to check whether list is empty or null
     * @param list
     * @return
     */
    public boolean checkListIsEmpty(List list) {

        return ((null != list) && !list.isEmpty());
    }
    
    /**
     * 
     */
    public boolean checkComments(String comment) {

        return !StringUtils.isBlank(comment.replace(CSIFeedConstants.START_SBRACKET,
                CSIFeedConstants.EMPTY_STRING).replace(CSIFeedConstants.END_SBRACKET, CSIFeedConstants.EMPTY_STRING));
    }
    
    /**
     * return instance of class passed
     * @param <T>
     * @param clazz
     * @param obj
     * @return
     */
    public <T> T getObject(Class<T> clazz, T obj) {
        T object = obj;
        if (object == null) {
            try {
                object = clazz.newInstance();
            } catch (Exception e) {
                log.warn(e.getMessage());
            }
        }
        return object;
    }
    /**
     * To format date.
     * @param dateValue
     * @return
     */
    public static String formatDate(String dateValue) {
        
        DateFormat sourceDF = new SimpleDateFormat(CSIFeedConstants.SOURCE_FORMAT);
        DateFormat targetDF = new SimpleDateFormat(CSIFeedConstants.TARGET_FORMAT);
        String formatedDate = null;
        try {
            formatedDate = targetDF.format(sourceDF.parse(dateValue));
        } catch (ParseException e) {
        	 log.warn(e.getMessage());
        }
        catch (Exception e) {
        	 log.warn(e.getMessage());
        }
        return formatedDate;
        
    }


}
