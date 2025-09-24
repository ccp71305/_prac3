package com.inttra.mercury.booking.model.request.validation;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.common.validation.TemperatureFormatValidationAndConversion;
import com.inttra.mercury.booking.dgs.validation.DGSApiValidations;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.AcidConcentration;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.RadioactivityMeasure;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.GoodsReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.SegregationGroup;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.MessageGenerator;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import org.apache.commons.lang3.StringUtils;

import jakarta.validation.ConstraintViolation;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class CargoValidations {
    private static final String ERROR_215094 = "215094";
    private static final String ERROR_215095 = "215095";
    private static final String ERROR_215096 = "215096";
    private static final String ERROR_215097 = "215097";
    private static final String ERROR_999990 = "999990";
    private static final String ERROR_215147 = "215147";
    private static final String ERROR_215331 = "215331";
    public static final String ERROR_215333 = "215333";

    public static final String ERROR_996003 = "996003";
    public static final String ERROR_996004 = "996004";
    public static final String ERROR_996005 = "996005";
    public static final String ERROR_996006 = "996006";
    public static final String ERROR_996007 = "996007";
    public static final String ERROR_996008 = "996008";
    public static final String ERROR_996009 = "996009";
    public static final String ERROR_996010 = "996010";
    public static final String ERROR_996011 = "996011";
    public static final String ERROR_996012 = "996012";
    public static final String ERROR_996013 = "996013";
    public static final String ERROR_996014 = "996014";
    public static final String ERROR_996015 = "996015";
    public static final String ERROR_996016 = "996016";
    public static final String ERROR_996017 = "996017";
    public static final String ERROR_996018 = "996018";
    public static final String ERROR_221056 = "221056";
    public static final String ERROR_221063 = "221063";
    public static final String ERROR_996019 = "996019";
    public static final String ERROR_997010 = "997010";
    public static final String ERROR_997011 = "997011";
    public static final String ERROR_997012 = "997012";
    public static final String ERROR_997013 = "997013";
    public static final String ERROR_997014 = "997014";
    public static final String ERROR_997015 = "997015";
    public static final String ERROR_997016 = "997016";
    public static final String ERROR_997017 = "997017";
    public static final String ERROR_997018 = "997018";
    public static final String ERROR_997021 = "997021";
    public static final String ERROR_997022 = "997022";
    public static final String ERROR_997023 = "997023";
    public static final String ERROR_997024 = "997024";
    
    
    private static final MessageSupport referenceMessages = new MessageSupport("ReferenceValidations");
    private static final MessageSupport messages = new MessageSupport("CargoValidations");
   

    private final ValidationHelper validationHelper;
    private final ReferenceDataService referenceDataService;
    private final DGSApiValidations dgsApiValidations;

    @Inject
    public CargoValidations(ValidationHelper validationHelper, ReferenceDataService referenceDataService, DGSApiValidations dgsApiValidations) {
        this.validationHelper = validationHelper;
        this.referenceDataService = referenceDataService;
        this.dgsApiValidations = dgsApiValidations;
    }

    public List<ValidationError> executeCargoValidations(BookingRequestContract bookingRequestContract,
                                                         ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<>();
        List<String> splitContainerNumbers = new ArrayList<>();
        List<Integer> outerLineItemNumbers = new ArrayList<>();
        Map<Integer, Set<com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType>> packageLineItem = new HashMap<>();
        for (int index = 0; index < bookingRequestContract.calcPackageDetails().size(); index++) {
            PackageDetails packageDetail = bookingRequestContract.calcPackageDetails().get(index);

            //line item number validation ION-3158
            if (packageDetail.getPackageType() != null && packageDetail.getLineNumber()!=null) {
                checkDuplicateLineItemNumber(packageDetail,errors, outerLineItemNumbers, index+1);
            }
            //ION-7198
            if (packageDetail.getLineNumber() == null){
                errors.add(ValidationError.builder(messages, ERROR_997023)
                        .cargoLineNumber(index + 1)
                        .build());
            }else if (String.valueOf(packageDetail.getLineNumber()).length() > 5){
                errors.add(ValidationError.builder(messages, ERROR_997024)
                        .identifierValue(String.valueOf(packageDetail.getLineNumber()))
                        .cargoLineNumber(index + 1)
                        .build());
            }

            populatePackageLineItem(packageLineItem, packageDetail);

            // weight validation
            if (packageDetail.getGoodsGrossWeight() != null) {
                String grossWeightValue = packageDetail.getGoodsGrossWeight().getWeightValue();
                if (!Strings.isNullOrEmpty(grossWeightValue)) {
                    if (!(validationHelper.checkForPositiveWholeNumber(grossWeightValue) ||
                            validationHelper.checkForThreeDecimalPoint(grossWeightValue))) {
                        errors.add(ValidationError.builder(messages, ERROR_215094)
                                .identifierValue(grossWeightValue).actualLength(index + 1)
                                .packageType(packageDetail.getPackageType() != null ? packageDetail.getPackageType().toString() : "OUTER")
                                .build());
                    }
                    if (errors.isEmpty()  && validationHelper.checkForDecimalPointWithZeroDigit(grossWeightValue)) {
                        packageDetail.getGoodsGrossWeight().setWeightValue("0".concat(grossWeightValue));
                    }
                }
            }

            // volume validation
            if (packageDetail.getGoodsGrossVolume() != null) {
                String grossVolumeValue = String.valueOf(packageDetail.getGoodsGrossVolume().getVolumeValue());
                if (!Strings.isNullOrEmpty(grossVolumeValue)) {
                    if (!(validationHelper.checkForPositiveWholeNumber(grossVolumeValue) ||
                            validationHelper.checkForFourDecimalPoint(grossVolumeValue))) {
                        errors.add(ValidationError.builder(messages, ERROR_215097)
                                .identifierValue(grossVolumeValue).actualLength(index + 1)
                                .build());
                    }
                    if (errors.isEmpty()  && validationHelper.checkForDecimalPointWithZeroDigit(grossVolumeValue)) {
                        packageDetail.getGoodsGrossVolume().setVolumeValue("0".concat(grossVolumeValue));
                    }
                }
            }
            
            // net weight validation 
            if (packageDetail.getGoodsNetWeight() != null) {
                String netWeightValue = packageDetail.getGoodsNetWeight().getWeightValue();
                if (!Strings.isNullOrEmpty(netWeightValue)) {
                    if (!(validationHelper.checkForPositiveWholeNumber(netWeightValue) ||
                            validationHelper.checkForThreeDecimalPoint(netWeightValue))) {
                        errors.add(ValidationError.builder(messages, ERROR_215094)
                                .identifierValue(netWeightValue).actualLength(index + 1)
                                .packageType(packageDetail.getPackageType() != null ? packageDetail.getPackageType().toString() : "OUTER")
                                .build());
                    }
                    if (errors.isEmpty()  && validationHelper.checkForDecimalPointWithZeroDigit(netWeightValue)) {
                        packageDetail.getGoodsNetWeight().setWeightValue("0".concat(netWeightValue));
                    }
                }
            }
            
            // marks and number validations 
            if (packageDetail.getMarksAndNumbers() != null && !packageDetail.getMarksAndNumbers().isEmpty()) {
                validateMarksAndNumbers(packageDetail, errors, index);
            }

            //check references
            if (packageDetail.getGoodsReferences() != null) {
                checkReferenceLength(packageDetail.getGoodsReferences(), errors);
            }

            //check package type code
            checkPackageTypeCode(packageDetail, errors, index+1);

            //DGS Validations
            if (packageDetail.getDangerousGoods() != null && !packageDetail.getDangerousGoods().isEmpty()) {
                checkDgsPackageDetails(packageDetail, errors, index+1, bookingRequestContract.calcPackageDetails());
                dgsValidations(packageDetail.getDangerousGoods(), errors, index+1);
                // Enabling specific DGS rules per ION-2753
                dgsApiValidations.validate(packageDetail.getDangerousGoods(), errors, bookingRequestContract.getChannel(), 
                        bookingRequestContract.calcEquipment());
            }/*else{
            //PDSUPPORT-130259
                //currently implementing only package type validation for NON-DGS as per scope of ION-4367
                //Other missing validations will be implemented after confirmation from Product
                if (StringUtils.isNotBlank(packageDetail.getTypeValue())) {
                    validatePackageTypeValue(packageDetail, errors, index+1);
                }
                if (StringUtils.isNotBlank(packageDetail.getInTypeValue())) {
                    validateInPackageTypeValue(packageDetail, errors, index+1);
                }
                if (StringUtils.isNotBlank(packageDetail.getInInTypeValue())) {
                    validateInInPackageTypeValue(packageDetail, errors, index+1);
                }
            }*/

            //221063 : SGP Container Number collections
            if (packageDetail.getSplitGoodsDetailsList() != null && !packageDetail.getSplitGoodsDetailsList().isEmpty()) {
                int finalIndex = index;
                packageDetail.getSplitGoodsDetailsList().forEach(s -> {
                    if (StringUtils.isNotBlank(s.getEquipmentIdentifier())) {
                        splitContainerNumbers.add(s.getEquipmentIdentifier());
                    } else {
                        errors.add(ValidationError.builder(messages, ERROR_997022)
                                .cargoLineNumber(finalIndex + 1)
                                .build()); 
                    }
                    
                });
            }

            if (packageDetail.getDangerousGoods() != null && !packageDetail.getDangerousGoods().isEmpty()) {
                int finalIndex = index;
                packageDetail.getDangerousGoods().forEach(d -> {
                    if (d.getSplitGoodsDetails() != null && !d.getSplitGoodsDetails().isEmpty()) {
                        d.getSplitGoodsDetails().forEach(s -> {
                            if (StringUtils.isNotBlank(s.getEquipmentIdentifier())) {
                                splitContainerNumbers.add(s.getEquipmentIdentifier());
                            } else {
                                errors.add(ValidationError.builder(messages, ERROR_997022)
                                        .cargoLineNumber(finalIndex + 1)
                                        .build());
                            }
                        });
                    }
                });
            }

        }

        //use packageLineItem to see if package type hierarchy is maintained
        checkPackageTypeHierarchy(errors, packageLineItem);

        if (!splitContainerNumbers.isEmpty()) {
            matchSplitContainerNumber(splitContainerNumbers, bookingRequestContract, validationContext, errors);
        }
        return errors;
    }

    public void populatePackageLineItem(Map<Integer, Set<com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType>> packageLineItem, PackageDetails packageDetail) {
        //gets all the package types available for a line number (OUTER,INNER,INNER INNER,SINGLELINE)
        if(packageDetail.getLineNumber()!=null && packageDetail.getPackageType()!=null) {
            if (packageLineItem.containsKey(packageDetail.getLineNumber())) {
                packageLineItem.get(packageDetail.getLineNumber()).add(packageDetail.getPackageType());
            }else{
                Set<com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType> types = new HashSet<>();
                types.add(packageDetail.getPackageType());
                packageLineItem.put(packageDetail.getLineNumber(),types);
            }
        }
    }

    //ION-3159
    public void checkPackageTypeHierarchy(List<ValidationError> errors, Map<Integer, Set<com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType>> packageLineItem) {
        if(!packageLineItem.isEmpty()){
            packageLineItem.forEach((key, val)->{
                if(val.contains(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER)
                && !val.contains(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER)){
                    //INNER EXISTS WITHOUT OUTER FOR SAME LINE ITEM NUMBER
                    errors.add(ValidationError.builder(messages, ERROR_997017)
                            .cargoLineNumber(key)
                            .build());
                }else if(val.contains(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER)
                && !val.contains(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER)){
                    //INNER INNER EXISTS WITHOUT INNER FOR SAME LINE ITEM NUMBER
                    errors.add(ValidationError.builder(messages, ERROR_997018)
                            .cargoLineNumber(key)
                            .build());
                }

            });
        }
    }

    //ION-3158
    protected void checkDuplicateLineItemNumber(PackageDetails packageDetail,List<ValidationError> errors, List<Integer> outerLineItemNumbers,
                                                     int cargoIndex) {
        if(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER==packageDetail.getPackageType()
                    || com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.SINGLELINE==packageDetail.getPackageType()){
            if(outerLineItemNumbers.contains(packageDetail.getLineNumber())){
                errors.add(ValidationError.builder(messages, ERROR_997016).
                        cargoLineNumber(cargoIndex).
                        invalidFieldValue(String.valueOf(packageDetail.getLineNumber())).build());
            }else{
                outerLineItemNumbers.add(packageDetail.getLineNumber());
            }
        }
    }

    protected void checkPackageTypeCode(PackageDetails packageDetail, List<ValidationError> errors,int cargoIndex) {

        if (StringUtils.isNotBlank(packageDetail.getTypeCode())
        && PackageTypeCodeType.fetchValue(packageDetail.getTypeCode())==null) {
            errors.add(ValidationError.builder(messages, ERROR_997015).cargoLineNumber(cargoIndex).invalidFieldValue(packageDetail.getTypeCode()).build());
        }

        if (StringUtils.isNotBlank(packageDetail.getInTypeCode())
                && PackageTypeCodeType.fetchValue(packageDetail.getInTypeCode()) == null) {
            errors.add(ValidationError.builder(messages, ERROR_997015).cargoLineNumber(cargoIndex).invalidFieldValue(packageDetail.getInTypeCode()).build());
        }

        if (StringUtils.isNotBlank(packageDetail.getInInTypeCode())
                && PackageTypeCodeType.fetchValue(packageDetail.getInInTypeCode()) == null) {
            errors.add(ValidationError.builder(messages, ERROR_997015).cargoLineNumber(cargoIndex).invalidFieldValue(packageDetail.getInInTypeCode()).build());
        }
    }

    private void validateMarksAndNumbers(PackageDetails packageDetails, List<ValidationError> errors, int index) {
        if (packageDetails != null && packageDetails.getMarksAndNumbers() != null && !packageDetails.getMarksAndNumbers().isEmpty()) {
            if (packageDetails.getMarksAndNumbers().size() > 9) {
                errors.add(ValidationError.builder(messages, ERROR_215095)
                        .actualLength(index + 1).build());

            } else {
                AtomicInteger lineNumber = new AtomicInteger();
                AtomicInteger elementNumber = new AtomicInteger();
                packageDetails.getMarksAndNumbers().forEach(marksAndNumber -> {
                    lineNumber.getAndIncrement();
                    if (marksAndNumber != null && marksAndNumber.getMarks() != null && !marksAndNumber.getMarks().isEmpty()) {
                                                
                        marksAndNumber.getMarks().forEach(marks -> {
                            int line = lineNumber.get();
                            if (lineNumber.intValue() != line || elementNumber.intValue() == 10) {
                                elementNumber.set(1);
                            }else {
                                elementNumber.getAndIncrement();
                            }
                            
                            if (marks != null && marks.length() > 35) {
                                
                                errors.add(ValidationError.builder(messages, ERROR_215096)
                                        .actualLength(index + 1)
                                        .marksAndNumberLineNumber(lineNumber.get())
                                        .marksAndNumberElementNumber(elementNumber.get())
                                        .build());
                            }
                        });
                    }
                });
            }
        }
    }
    
    private void checkReferenceLength(List<GoodsReference> references, List<ValidationError> errors) {
            references.forEach(reference -> {
                        switch (reference.getType().toString()) {
                            case "UniqueConsignmentNumber":
                            case "CanadianCargoControlNumber":
                                if (StringUtils.isNotBlank(reference.getValue()) && reference.getValue().length() > 45) {
                                    errors.add(ValidationError.builder(referenceMessages, ERROR_999990)
                                            .name(reference.getType().getDescription())
                                            .actualLength(45)
                                            .identifierValue(reference.getValue().substring(0, 25))
                                            .build());
                                }
                                break;
                            default:
                                if (StringUtils.isNotBlank(reference.getValue()) && reference.getValue().length() > 35) {
                                    errors.add(ValidationError.builder(referenceMessages, ERROR_999990)
                                            .name(reference.getType().getDescription())
                                            .actualLength(35)
                                            .identifierValue(reference.getValue().substring(0, 25))
                                            .build());
                                }
                                break;

                        }
                    }
            );
    }

    void dgsValidations(List<DangerousGoods> dangerousGoods, List<ValidationError> errors, int cargoIndex){
        dangerousGoods.forEach(dangerousGood -> {

            if (StringUtils.isEmpty(dangerousGood.getUndgNumber())) {
                errors.add(ValidationError.builder(messages, ERROR_215333).cargoLineNumber(cargoIndex).build());
            }

            if (StringUtils.isNotBlank(dangerousGood.getUndgNumberVariant()) &&
                    dangerousGood.getUndgNumberVariant().length() > 4) {
                errors.add(ValidationError.builder(messages, ERROR_996019)
                        .identifierValue(dangerousGood.getUndgNumberVariant()).cargoLineNumber(cargoIndex).build());
            }

            if (StringUtils.isNotBlank(dangerousGood.getCode())){
                checkShipperName(dangerousGood, errors);
                flashPointTemperatureFormatCheck(dangerousGood, errors);
            }
            if (dangerousGood.getNetNetWeight() != null) {
            	checkDgsNetNetWeight(dangerousGood.getNetNetWeight(), errors);
            }
            if (dangerousGood.getNetVolume() != null) {
            	checkDgsNetVolume(dangerousGood.getNetVolume(), errors);
            }
            if (dangerousGood.getContacts() != null) {
            	checkDgsContacts(dangerousGood.getContacts(), errors);
            }
            if (dangerousGood.getRadioactivity() != null) {
            	checkDgsRadioactivity(dangerousGood.getRadioactivity(), errors);
            }
            if (dangerousGood.getAcidConcentration() != null) {
            	checkDgsAcidConcentration(dangerousGood.getAcidConcentration(), errors);
            }

            if (dangerousGood.getEndOfHoldingTime() != null) {
                try{
                    DateFormat.CCYYMMDD.toLocalDateTime(dangerousGood.getEndOfHoldingTime().getDateValue());
                }catch(DateTimeParseException dpe) {
                    errors.add(ValidationError.builder(messages, ERROR_996018).cargoLineNumber(cargoIndex).datevalue(dangerousGood.getEndOfHoldingTime().getDateValue()).build());
                }
            }
            //as part of changing segregation groups to a list in 23.1
            if(dangerousGood.getSegregationGroup() != null){
                errors.add(ValidationError.builder(messages, ERROR_997010).cargoLineNumber(cargoIndex).build());
            }

            //When "None" is present, there should not be any other Segregation Group Codes.
            List<SegregationGroup> segregationGroups = dangerousGood.getSegregationGroups();
            if(segregationGroups != null && !segregationGroups.isEmpty() ){
                if(segregationGroups.size()>4){
                    errors.add(ValidationError.builder(messages, ERROR_997013).cargoLineNumber(cargoIndex).build());
                }
                if(segregationGroups.contains(SegregationGroup.None)){

                if (segregationGroups.stream()
                        .anyMatch(seg -> seg != SegregationGroup.None)) {
                    errors.add(ValidationError.builder(messages, ERROR_997012).cargoLineNumber(cargoIndex).build());
                }
            }

            }

            List<String> validInhalantHzdVals = Arrays.asList("A","B","C","D","true");
            if (StringUtils.isNotBlank(dangerousGood.getInhalantHazard())
                    && !validInhalantHzdVals.contains(dangerousGood.getInhalantHazard())) {
                errors.add(ValidationError.builder(messages, ERROR_997014).cargoLineNumber(cargoIndex).build());
            }

            if (dangerousGood.getSadp() != null && StringUtils.isNotBlank(dangerousGood.getSadp().getValue())
                        && dangerousGood.getSadt()!=null && StringUtils.isNotBlank(dangerousGood.getSadt().getValue())) {
                errors.add(ValidationError.builder(messages, ERROR_997011).cargoLineNumber(cargoIndex).build());
            }
        });
    }

    //215147 - A proper shipping name is required for dangerous goods.
    private void checkShipperName(DangerousGoods dangerousGoods, List<ValidationError> errors) {
        if(StringUtils.isBlank(dangerousGoods.getShippingName())) {
            errors.add(ValidationError.builder(messages, ERROR_215147) .build());
        }
    }

    //215331: The format of the dangerous goods flash point temperature is invalid.
    private void flashPointTemperatureFormatCheck(DangerousGoods dangerousGoods, List<ValidationError> errors) {
        if (!Strings.isNullOrEmpty(dangerousGoods.getShipmentFlashpoint())) {
            String convertedTemp = TemperatureFormatValidationAndConversion.validateAndConvertValues(dangerousGoods.getShipmentFlashpoint());
            if (convertedTemp == null) {
                errors.add(ValidationError.builder(messages, ERROR_215331).build());
            } else {
                dangerousGoods.setShipmentFlashpoint(convertedTemp);
            }
        }
    }

    
    // enforce rules for package details related to DGS cargo
    public void checkDgsPackageDetails(PackageDetails packageDetail, List<ValidationError> errors, int cargoIndex,
                                       List<PackageDetails> packageDetails) {
        validatePackageDetails(packageDetail, errors, cargoIndex);
        validateInnerPack(packageDetail, errors, cargoIndex);
        validateInnerInnerPack(packageDetail, errors, cargoIndex);
        validateOuterPackageTypeForDangerousGoods(packageDetail, errors, packageDetails);
    }

    private void validateOuterPackageTypeForDangerousGoods(PackageDetails packageDetail, List<ValidationError> errors, List<PackageDetails> packageDetails) {
        if (packageDetail.getDangerousGoods() != null && !packageDetail.getDangerousGoods().isEmpty()){
            PackageDetails outerPack;
            if (com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.SINGLELINE != packageDetail.getPackageType() &&
                    com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER != packageDetail.getPackageType()) {
                outerPack = getOuterPack(packageDetail, packageDetails);
            } else {
                outerPack = packageDetail;
            }

            int outerPackIndex = packageDetails.indexOf(outerPack) + 1;
            if (outerPack == null || outerPack.getCount() == null || outerPack.getCount() <=0) {
                errors.add(ValidationError.builder(messages, ERROR_996016).cargoLineNumber(outerPackIndex).build());
            }

            if (outerPack == null || (outerPack.getTypeValue() == null && outerPack.getTypeDescription() == null)) {
                errors.add(ValidationError.builder(messages, ERROR_996017).cargoLineNumber(outerPackIndex).build());
            } else if (outerPack != null && outerPack.getTypeValue() != null &&
                    com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.SINGLELINE != packageDetail.getPackageType() &&
                    com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER != packageDetail.getPackageType()) {
                validatePackageTypeValue(outerPack, errors, outerPackIndex);
            }
        }
    }

    public void validatePackageDetails(PackageDetails packageDetail, List<ValidationError> errors, int cargoIndex) {
        if (!(packageDetail.getCount() == null && packageDetail.getTypeCode() == null && packageDetail.getTypeValue() == null)) {
            if (packageDetail.getCount() == null) {
                if(packageDetail.getPackageType() != null) {
                    errors.add(ValidationError.builder(messages, ERROR_996004).packageType(String.valueOf(packageDetail.getPackageType()))
                            .cargoLineNumber(cargoIndex).build());
                }else{/** for xml bookings, when count is missing in the request, the package type is not mapped from contivo as per rule.
                        This in turn throws a null pointer when above error message ERROR_996004 was being created. New error message added for
                         user clarity.
                    **/
                    errors.add(ValidationError.builder(messages, ERROR_997021)
                            .cargoLineNumber(cargoIndex).build());
                }
            } else if (packageDetail.getCount() < 1 || packageDetail.getCount() > 99999999) {
                errors.add(ValidationError.builder(messages, ERROR_996003).packageType(String.valueOf(packageDetail.getPackageType()))
                        .cargoLineNumber(cargoIndex).build());
            }
            if (StringUtils.isBlank(packageDetail.getTypeValue()) && StringUtils.isBlank(packageDetail.getTypeDescription())) {
                errors.add(ValidationError.builder(messages, ERROR_996005).packageType(String.valueOf(packageDetail.getPackageType()))
                        .cargoLineNumber(cargoIndex).build());
            } else if (StringUtils.isNotBlank(packageDetail.getTypeValue())) {
                validatePackageTypeValue(packageDetail, errors, cargoIndex);
            }
        }
    }

    private void validateInnerInnerPack(PackageDetails packageDetail, List<ValidationError> errors, int cargoIndex) {
        if ((com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.SINGLELINE == packageDetail.getPackageType()
                || com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER == packageDetail.getPackageType())
                && !(packageDetail.getInInCount() == null && packageDetail.getInInTypeCode() == null && packageDetail.getInInTypeValue() == null)) {
            if (packageDetail.getInInCount() == null) {
                errors.add(ValidationError.builder(messages, ERROR_996004).packageType(packageDetail.getPackageType().toString())
                        .cargoLineNumber(cargoIndex).build());
            } else if (packageDetail.getInInCount() < 1 || packageDetail.getInInCount() > 99999999) {
                errors.add(ValidationError.builder(messages, ERROR_996003).packageType(packageDetail.getPackageType().toString())
                        .cargoLineNumber(cargoIndex).build());
            }
            if (StringUtils.isBlank(packageDetail.getInInTypeValue()) && StringUtils.isBlank(packageDetail.getInInTypeDescription())) {
                errors.add(ValidationError.builder(messages, ERROR_996005).packageType(packageDetail.getPackageType().toString())
                        .cargoLineNumber(cargoIndex).build());
            } else if (StringUtils.isNotBlank(packageDetail.getInInTypeValue())) {
                validateInInPackageTypeValue(packageDetail, errors, cargoIndex);
            }
        }
    }

    private void validateInnerPack(PackageDetails packageDetail, List<ValidationError> errors, int cargoIndex) {
        if ((com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.SINGLELINE == packageDetail.getPackageType()
                || com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER == packageDetail.getPackageType())
                && !(packageDetail.getInCount() == null && packageDetail.getInTypeCode() == null && packageDetail.getInTypeValue() == null)) {
            if (packageDetail.getInCount() == null) {
                errors.add(ValidationError.builder(messages, ERROR_996004).packageType(packageDetail.getPackageType().toString())
                        .cargoLineNumber(cargoIndex).build());
            } else if (packageDetail.getInCount() < 1 || packageDetail.getInCount() > 99999999) {
                errors.add(ValidationError.builder(messages, ERROR_996003).packageType(packageDetail.getPackageType().toString())
                        .cargoLineNumber(cargoIndex).build());
            }
            if (StringUtils.isBlank(packageDetail.getInTypeValue()) && StringUtils.isBlank(packageDetail.getInTypeDescription())) {
                errors.add(ValidationError.builder(messages, ERROR_996005).packageType(packageDetail.getPackageType().toString())
                        .cargoLineNumber(cargoIndex).build());
            } else if (StringUtils.isNotBlank(packageDetail.getInTypeValue())) {
                validateInPackageTypeValue(packageDetail, errors, cargoIndex);
            }
        }
    }

    private void validatePackageTypeValue(PackageDetails packageDetail, List<ValidationError> errors, int cargoIndex) {
        Optional<PackageType> packageType = Optional.empty();
        if (packageDetail.getTypeCode() != null) {
            if (PackageTypeCodeType.fetchValue(packageDetail.getTypeCode()) == PackageTypeCodeType.IMO) {
                packageType = referenceDataService.getDangerousPackageType(packageDetail.calcPackageTypeCodeType(),
                        packageDetail.getTypeValue());
            } else {
                packageType = referenceDataService.getPackageType(packageDetail.calcPackageTypeCodeType(), packageDetail.getTypeValue());
            }
        }

        if (!packageType.isPresent()) {
            errors.add(ValidationError.builder(messages, ERROR_996006).cargoLineNumber(cargoIndex)
                    .identifierValue(packageDetail.getTypeValue()).packageType(packageDetail.getPackageType().toString()).build());
        }
    }

    private void validateInPackageTypeValue(PackageDetails packageDetail, List<ValidationError> errors,
                                            int cargoIndex) {
        Optional<PackageType> packageType = Optional.empty();
        if (packageDetail.getInTypeCode() != null) {
            if (PackageTypeCodeType.fetchValue(packageDetail.getInTypeCode()) == PackageTypeCodeType.IMO) {
                packageType = referenceDataService.getDangerousPackageType(packageDetail.calcInPackageTypeCodeType(),
                        packageDetail.getInTypeValue());
            } else {
                packageType = referenceDataService.getPackageType(packageDetail.calcInPackageTypeCodeType(),
                        packageDetail.getInTypeValue());
            }
        }

        if (!packageType.isPresent()) {
            errors.add(ValidationError.builder(messages, ERROR_996006).cargoLineNumber(cargoIndex)
                    .identifierValue(packageDetail.getInTypeValue()).packageType(packageDetail.getPackageType().toString()).build());
        }
    }

    private void validateInInPackageTypeValue(PackageDetails packageDetail, List<ValidationError> errors,
                                            int cargoIndex) {
        Optional<PackageType> packageType = Optional.empty();
        if (packageDetail.getInInTypeCode() != null) {
            if (PackageTypeCodeType.fetchValue(packageDetail.getInInTypeCode()) == PackageTypeCodeType.IMO) {
                packageType = referenceDataService.getDangerousPackageType(packageDetail.calcInInPackageTypeCodeType(),
                        packageDetail.getInInTypeValue());
            } else {
                packageType = referenceDataService.getPackageType(packageDetail.calcInInPackageTypeCodeType(),
                        packageDetail.getInInTypeValue());
            }
        }

        if (!packageType.isPresent()) {
            errors.add(ValidationError.builder(messages, ERROR_996006).cargoLineNumber(cargoIndex)
                    .identifierValue(packageDetail.getInInTypeValue()).packageType(packageDetail.getPackageType().toString()).build());
        }
    }

    private static PackageDetails getOuterPack(PackageDetails packageDetail, List<PackageDetails> packageDetails) {
        PackageDetails outerPack = null;

        List<PackageDetails> outerPacks =
                packageDetails.stream().filter(packageDetails1 -> (packageDetails1.getLineNumber()==null && packageDetail.getLineNumber()==null) 
                                || (packageDetails1.getLineNumber() !=null && packageDetails1.getLineNumber().equals(packageDetail.getLineNumber())))
                        .filter(packageDetails1 -> com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER == packageDetails1.getPackageType())
                        .collect(Collectors.toList());
        if (!outerPacks.isEmpty()) {
            outerPack = outerPacks.get(0);
        }

        return outerPack;
    }

    public static void checkDgsNetNetWeight(Weight weight, List<ValidationError> errors) {
    	String weightValue = weight.getWeightValue();
    	if (weightValue != null) {
    		if (weightValue.contains(",")) {
        		errors.add(ValidationError.builder(messages, ERROR_996008).build());
    		} else {
    			try {
    				Double.parseDouble(weightValue);
    				if (Weight.isInvalidWeight(weightValue)) {
        	    		errors.add(ValidationError.builder(messages, ERROR_996007).build());
    				}
    			} catch (NumberFormatException e) {
    	    		errors.add(ValidationError.builder(messages, ERROR_996007).build());
    			}
    		}
    	}
    }
    
    public static void checkDgsNetVolume(Volume volume, List<ValidationError> errors) {
    	String volumeValue = volume.getVolumeValue();
    	if (volumeValue != null) {
    		if (volumeValue.contains(",")) {
    			errors.add(ValidationError.builder(messages, ERROR_996010).build());
    		} else {
    			try {
    				Double.parseDouble(volumeValue);
    				if (Volume.isInvalidVolume(volumeValue)) {
        				errors.add(ValidationError.builder(messages, ERROR_996009).build());
    				}
    			} catch (NumberFormatException e) {
    				errors.add(ValidationError.builder(messages, ERROR_996009).build());
    			}
    		}
    	}
    }
    
    public static void checkDgsContacts(List<Contact> contacts, List<ValidationError> errors) {
    	for (Contact contact : contacts) {
    		if (StringUtils.isNotBlank(contact.getName()) && (contact.getPhones() == null || contact.getPhones().stream().allMatch(StringUtils::isBlank))) {
    			errors.add(ValidationError.builder(messages, ERROR_996011).build());
    		}
    	}
    }
    
    public static void checkDgsRadioactivity(RadioactivityMeasure radioactivityMeasure, List<ValidationError> errors) {
    	String value = radioactivityMeasure.getValue();
    	if (value != null) {
        	if (value.contains(",")) {
        		errors.add(ValidationError.builder(messages, ERROR_996012).build());
        	} else {
        		try {
        			double val = Double.parseDouble(value);
        			if (val < 0.0 || RadioactivityMeasure.isInvalidValue(value)) {
        				errors.add(ValidationError.builder(messages, ERROR_996013).build());
        			}
        		} catch (NumberFormatException e) {
        			errors.add(ValidationError.builder(messages, ERROR_996013).build());
        		}
        	}
    	}
    }
    
    public static void checkDgsAcidConcentration(AcidConcentration acidConcentration, List<ValidationError> errors) {
    	String value = acidConcentration.getValue();
    	if (value != null) {
    		if (value.contains(",")) {
    			errors.add(ValidationError.builder(messages, ERROR_996014).build());
    		} else {
    			try {
    				double val = Double.parseDouble(value);
    				if (val < 0.0 || AcidConcentration.isInvalidValue(value)) {
    					errors.add(ValidationError.builder(messages, ERROR_996015).build());
    				}
    			} catch (NumberFormatException e) {
					errors.add(ValidationError.builder(messages, ERROR_996015).build());
    			}
    		}
    	}
    }

    //221056:A booking request must include at least one line item of cargo.
    public List<ValidationError> checkCargoCount(BookingRequestContract bookingRequestContract, ValidationContext validationContext) {
        List<ValidationError> error = new ArrayList<>();
        List<PackageDetails> packageDetailsList = bookingRequestContract.calcPackageDetails();

        if (packageDetailsList.isEmpty()) {
            error.add(ValidationError.builder(messages, ERROR_221056).build());
        }
        return error;
    }
    
    public static final class Error996001MessageGenerator implements MessageGenerator<Object> {
		@Override
		public String generateMessage(Object contract, ValidationContext context,
				ConstraintViolation<?> constraintViolation) {
			return messages.getString(DangerousGoods.ERROR_996001, context.getLocale() != null ? context.getLocale() : Locale.getDefault());
		}
    }

    public static final class Error996002MessageGenerator implements MessageGenerator<Object> {
		@Override
		public String generateMessage(Object contract, ValidationContext context,
				ConstraintViolation<?> constraintViolation) {
			return messages.getString(DangerousGoods.ERROR_996002, context.getLocale() != null ? context.getLocale() : Locale.getDefault());
		}
    }

    //221063 : SGP Container Number matches a Container Number in the Equipment Group for the transaction.
    public void matchSplitContainerNumber(List<String> splitContainerNumbers,
                                          BookingRequestContract bookingRequestContract,
                                          ValidationContext validationContext,
                                          List<ValidationError> errors) {
        List<String> containerNumbersInEquipment = new ArrayList<>();
        bookingRequestContract.calcEquipment().forEach(e -> {
                    if (StringUtils.isNotBlank(e.getIdentifierValue())) {
                        containerNumbersInEquipment.add(e.getIdentifierValue());
                    }
                }
        );

        splitContainerNumbers.stream()
                .filter(s -> !containerNumbersInEquipment.contains(s))
                .collect(Collectors.toList())
                .forEach(x -> errors.add(ValidationError.builder(messages, ERROR_221063)
                        .identifierValue(x)
                        .build()));

    }
}
