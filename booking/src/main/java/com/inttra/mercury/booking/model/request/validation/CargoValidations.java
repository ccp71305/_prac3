package com.inttra.mercury.booking.model.request.validation;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Common.Artifacts.AcidConcentration;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.RadioactivityMeasure;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.GoodsReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.MessageGenerator;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import com.inttra.mercury.util.CollectionSupport;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.validation.ConstraintViolation;

import org.apache.commons.lang3.StringUtils;

public class CargoValidations {
    private static final String ERROR_215094 = "215094";
    private static final String ERROR_215097 = "215097";
    private static final String ERROR_215077 = "215077";
    private static final String ERROR_999990 = "999990";
    private static final String ERROR_215147 = "215147";
    private static final String ERROR_215331 = "215331";
    public static final String ERROR_333333 = "333333";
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
    public static final String ERROR_221056 = "221056";
    public static final String ERROR_221063 = "221063";

    private static final String REEFER_TEMP_REGEX1 = "^(-{0,1})(\\d{3})$";
    private static final String REEFER_TEMP_REGEX2 = "^^(\\+{0,1})(\\d{3})$";
    private static final String REEFER_TEMP_REGEX3 = "^(-{0,1})(\\d{2})(\\.{1})(\\d{0,1})$";
    private static final String REEFER_TEMP_REGEX4 = "^(\\+{0,1})(\\d{2})(\\.{1})(\\d{0,1})$";

    public static final List<String> IMO_CODES = CollectionSupport.list(
			"1", "1.1", "1.2", "1.3", "1.4", "1.5", "1.6",
			"2", "2.1", "2.2", "2.3",
			"3", "3.1", "3.2", "3.3",
			"4", "4.1", "4.2", "4.3",
			"5", "5.1", "5.2",
			"6", "6.1", "6.2",
			"7",
			"8",
			"9");
    
    public static final List<String> PACKING_GROUPS = CollectionSupport.list("1", "2", "3");

    private static final MessageSupport referenceMessages = new MessageSupport("ReferenceValidations");
    private static final MessageSupport messages = new MessageSupport("CargoValidations");
    private static final MessageSupport generalMessages = new MessageSupport("ValidationSupport");
    private ValidationHelper validationHelper;
    private ReferenceDataService referenceDataService;

    @Inject
    public CargoValidations(ValidationHelper validationHelper, ReferenceDataService referenceDataService) {
        this.validationHelper = validationHelper;
        this.referenceDataService = referenceDataService;
    }

    public List<ValidationError> executeCargoValidations(BookingRequestContract bookingRequestContract,
                                                         ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<>();
        List<String> splitContainerNumbers = new ArrayList<>();
        for (int index = 0; index < bookingRequestContract.calcPackageDetails().size(); index++) {
            PackageDetails packageDetail = bookingRequestContract.calcPackageDetails().get(index);

            // weight validation
            if (packageDetail.getGoodsGrossWeight() != null) {
                String grossWeightValue = packageDetail.getGoodsGrossWeight().getWeightValue();
                if (!Strings.isNullOrEmpty(grossWeightValue)) {
                    if (!(validationHelper.checkForPositiveWholeNumber(grossWeightValue) ||
                            validationHelper.checkForThreeDecimalPoint(grossWeightValue))) {
                        errors.add(ValidationError.builder(messages, ERROR_215094)
                                .identifierValue(grossWeightValue).actualLength(index + 1)
                                .build());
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
                }
            }

            //check references
            if (packageDetail.getGoodsReferences() != null) {
                checkReferenceLength(packageDetail.getGoodsReferences(), errors);
            }

            //DGS Validations
            if(packageDetail.getDangerousGoods() != null && packageDetail.getDangerousGoods().size() >0 ){
            	checkDgsPackageDetails(packageDetail, errors);
                dgsValidations(packageDetail.getDangerousGoods(), errors);

            }

            //221063 : SGP Container Number collections
            if (packageDetail.getSplitGoodsDetailsList() != null && packageDetail.getSplitGoodsDetailsList().size() > 0) {
                packageDetail.getSplitGoodsDetailsList().forEach(s -> {
                    if (StringUtils.isNotBlank(s.getEquipmentIdentifier())) {
                        splitContainerNumbers.add(s.getEquipmentIdentifier());
                    }
                });
            }

            if (packageDetail.getDangerousGoods() != null && packageDetail.getDangerousGoods().size() > 0) {
                packageDetail.getDangerousGoods().forEach(d -> {
                    if (d.getSplitGoodsDetails() != null && d.getSplitGoodsDetails().size() > 0) {
                        d.getSplitGoodsDetails().forEach(s -> {
                            if (StringUtils.isNotBlank(s.getEquipmentIdentifier())) {
                                splitContainerNumbers.add(s.getEquipmentIdentifier());
                            }
                        });
                    }
                });
            }
        }

        if (splitContainerNumbers.size() > 0) {
            matchSplitContainerNumber(splitContainerNumbers, bookingRequestContract, validationContext, errors);
        }
        return errors;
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

    void dgsValidations(List<DangerousGoods> dangerousGoods, List<ValidationError> errors){
        dangerousGoods.forEach(dangerousGood -> {
            if(StringUtils.isNotBlank(dangerousGood.getCode())){
                checkShipperName(dangerousGood, errors);
                flashPointTemperatureFormatCheck(dangerousGood, errors);
                checkDgsImoCode("code", dangerousGood.getCode(), errors);
            }
            if (StringUtils.isNotBlank(dangerousGood.getImoCode1())) {
            	checkDgsImoCode("imoCode1", dangerousGood.getImoCode1(), errors);
            }
            if (StringUtils.isNotBlank(dangerousGood.getImoCode2())) {
            	checkDgsImoCode("imoCode2", dangerousGood.getImoCode2(), errors);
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
            if (!(dangerousGoods.getShipmentFlashpoint().matches(REEFER_TEMP_REGEX1)
                    || dangerousGoods.getShipmentFlashpoint().matches(REEFER_TEMP_REGEX2)
                    || dangerousGoods.getShipmentFlashpoint().matches(REEFER_TEMP_REGEX3)
                    || dangerousGoods.getShipmentFlashpoint().matches(REEFER_TEMP_REGEX4))) {
                errors.add(ValidationError.builder(messages, ERROR_215331).build());
            }
        }
    }
    
    
    // IMO code in supported list, use enum code
    public static void checkDgsImoCode(String fieldName, String imoCode, List<ValidationError> errors) {
    	if (!IMO_CODES.contains(imoCode)) {
    		errors.add(ValidationError.builder(generalMessages, ERROR_333333)
    				.invalidFieldName(fieldName)
                    .invalidFieldValue(imoCode)
                    .build());
    	}
    }
    
    // enforce rules for package details related to DGS cargo
    public void checkDgsPackageDetails(PackageDetails packageDetails, List<ValidationError> errors) {
        if(!(packageDetails.getCount() == null && packageDetails.getTypeCode() == null && packageDetails.getTypeValue() == null) ) {
            if (packageDetails.getCount() == null) {
                errors.add(ValidationError.builder(messages, ERROR_996004).build());
            } else if (packageDetails.getCount() < 1 || packageDetails.getCount() > 99999999) {
                errors.add(ValidationError.builder(messages, ERROR_996003).build());
            }
            if (StringUtils.isBlank(packageDetails.getTypeValue()) && StringUtils.isBlank(packageDetails.getTypeDescription())) {
                errors.add(ValidationError.builder(messages, ERROR_996005).build());
            } else if (StringUtils.isNotBlank(packageDetails.getTypeValue())) {
                Optional<PackageType> packageType = referenceDataService.getPackageType(packageDetails.calcPackageTypeCodeType(), packageDetails.getTypeValue());
                if (!packageType.isPresent()) {
                    errors.add(ValidationError.builder(messages, ERROR_996006).build());
                }
            }
        }
    }
    
    public static void checkDgsNetNetWeight(Weight weight, List<ValidationError> errors) {
    	String weightValue = weight.getWeightValue();
    	if (weightValue != null) {
    		if (weightValue.contains(",")) {
        		errors.add(ValidationError.builder(messages, ERROR_996008).build());
    		}
    		else {
    			try {
    				Double.parseDouble(weightValue);
    				if (Weight.isInvalidWeight(weightValue)) {
        	    		errors.add(ValidationError.builder(messages, ERROR_996007).build());
    				}
    			}
    			catch (NumberFormatException e) {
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
    		}
    		else {
    			try {
    				Double.parseDouble(volumeValue);
    				if (Volume.isInvalidVolume(volumeValue)) {
        				errors.add(ValidationError.builder(messages, ERROR_996009).build());
    				}
    			}
    			catch (NumberFormatException e) {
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
        	}
        	else {
        		try {
        			double val = Double.parseDouble(value);
        			if (val < 0.0 || RadioactivityMeasure.isInvalidValue(value)) {
        				errors.add(ValidationError.builder(messages, ERROR_996013).build());
        			}
        		}
        		catch (NumberFormatException e) {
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
    		}
    		else {
    			try {
    				double val = Double.parseDouble(value);
    				if (val < 0.0 || AcidConcentration.isInvalidValue(value)) {
    					errors.add(ValidationError.builder(messages, ERROR_996015).build());
    				}
    			}
    			catch (NumberFormatException e) {
					errors.add(ValidationError.builder(messages, ERROR_996015).build());
    			}
    		}
    	}
    }

    //221056:A booking request must include at least one line item of cargo.
    public List<ValidationError> checkCargoCount(BookingRequestContract bookingRequestContract, ValidationContext validationContext) {
        List<ValidationError> error = new ArrayList<>();
        List<PackageDetails> packageDetailsList = bookingRequestContract.calcPackageDetails();

        if (packageDetailsList.size() == 0) {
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
                .forEach(x -> {
                    errors.add(ValidationError.builder(messages, ERROR_221063)
                            .identifierValue(x)
                            .build());
                });

    }
}
