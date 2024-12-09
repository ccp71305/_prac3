package com.inttra.mercury.booking.dgs.validation;

import com.inttra.mercury.booking.dgs.service.DGSService;
import com.inttra.mercury.booking.dgs.service.DGSServiceCacheImpl;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.DGSDetails;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.util.CollectionSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static com.inttra.mercury.booking.dgs.validation.cargo.DGSEndOfHoldingCargoRuleTest.EOH_CARGORULE_TARGET_UNDG_NUMBER_LIST;
import static com.inttra.mercury.booking.dgs.validation.cargo.DGSEndOfHoldingRule.ERROR_997004;
import static com.inttra.mercury.booking.dgs.validation.cargo.DGSExplosiveCargoRule.ERROR_997001;
import static com.inttra.mercury.booking.dgs.validation.cargo.DGSExplosiveCargoRuleTest.NON_EXPLOSIVE_TYPE_IMO_CODE;
import static com.inttra.mercury.booking.dgs.validation.cargo.DGSFWClassificationCargoRuleTest.FWC_CARGORULE_TARGET_UNDG_NUMBER_LIST;
import static com.inttra.mercury.booking.dgs.validation.cargo.DGSFireworksClassification.ERROR_997002;
import static com.inttra.mercury.booking.dgs.validation.cargo.DGSExplosiveCargoRuleTest.EXPLOSIVE_TYPE_IMO_CODE;
import static com.inttra.mercury.booking.dgs.validation.cargo.DGSTechnicalNameReqdRule.ERROR_997008;
import static com.inttra.mercury.booking.dgs.validation.equipment.DGSEquipmentFumigationRule.ERROR_997003;
import static com.inttra.mercury.booking.dgs.validation.equipment.DGSEquipmentFumigationRuleTest.TARGET_UNDG_NUMBER;
import static com.inttra.mercury.booking.util.TestDataCreator.getDGSWithIMOCodeAndNetExplosiveWt;
import static com.inttra.mercury.booking.util.TestDataCreator.getDangerousGoodWithSpecificUNDG;
import static com.inttra.mercury.booking.util.TestDataCreator.getDangerousGoodWithSpecificUNDGAndEndOfHoldingTime;
import static com.inttra.mercury.booking.util.TestDataCreator.getDangerousGoodWithSpecificUNDGAndGeneralComments;
import static com.inttra.mercury.booking.util.TestDataCreator.getDangerousGoodWithTechnicalNameRequired;
import static com.inttra.mercury.booking.util.TestDataCreator.getEquipmentWithFumigationDateTimeTypeAndAmount;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class DGSApiValidationsTest {
    
    private DGSApiValidations dgsApiValidations;
    private DGSService dgsService;
    private DGSRulesFactory factory;

    @BeforeEach
    public void setUp() {
        dgsService = mock(DGSServiceCacheImpl.class);
        factory = new DGSRulesFactory(dgsService);
        dgsApiValidations = new DGSApiValidations(dgsService, factory);
    }

    @Test
    @Disabled
    public void test_dgsExplosiveCargoRule_channel() {
        DangerousGoods dgs = getDGSWithIMOCodeAndNetExplosiveWt(EXPLOSIVE_TYPE_IMO_CODE);
        List<ValidationError> errors = new ArrayList<ValidationError>();
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.API, Collections.emptyList());
        assertThat(errors).isNotNull().hasSize(0);         
        
        // remove net net weight 
        dgs.setNetNetWeight(null);
        errors.clear();
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.API, Collections.emptyList());
        assertThat(errors).isNotNull().hasSize(1).extracting(ValidationError::getCode).containsExactlyInAnyOrder(ERROR_997001);
        
        // Set channel to EDI 
        errors.clear();
        dgs.setNetNetWeight(Weight.builder().weightValue("").build());
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.EDI, Collections.emptyList());
        assertThat(errors).isNotNull().hasSize(1).extracting(ValidationError::getCode).containsExactlyInAnyOrder(ERROR_997001);
    }

    @Test
    @Disabled
    public void test_dgsTechnicalNameRequired_channel() {
        DangerousGoods dgs = getDangerousGoodWithTechnicalNameRequired();
        
        List<ValidationError> errors = new ArrayList<ValidationError>();
        when(dgsService.searchDGS(any())).thenReturn(Arrays.asList(DGSDetails.builder().technicalNameRequired(Boolean.TRUE).build()));
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.API, Collections.emptyList());
        assertThat(errors).isNotNull().hasSize(0);
        
        dgs.setTechnicalName(null);
        errors.clear();
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.API, Collections.emptyList());
        assertThat(errors).isNotNull().hasSize(1).extracting(ValidationError::getCode).containsExactlyInAnyOrder(ERROR_997008);

        // Set channel to EDI 
        errors.clear();
        dgs.setTechnicalName("");
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.EDI, Collections.emptyList());
        assertThat(errors).isNotNull().hasSize(1).extracting(ValidationError::getCode).containsExactlyInAnyOrder(ERROR_997008);
    }

    @Test
    @Disabled
    public void test_dgsFumigationRequired_channel() {
        DangerousGoods dgs = getDangerousGoodWithSpecificUNDG(TARGET_UNDG_NUMBER);
        Equipment equipment = getEquipmentWithFumigationDateTimeTypeAndAmount();

        List<ValidationError> errors = new ArrayList<ValidationError>();
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.API, CollectionSupport.list(equipment));
        assertThat(errors).isNotNull().hasSize(0);

        equipment.setFumigationTypeAndAmount(null);
        equipment.setFumigationTypeAndAmount(null);
        errors.clear();
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.API, CollectionSupport.list(equipment));
        assertThat(errors).isNotNull().hasSize(1).extracting(ValidationError::getCode).containsExactlyInAnyOrder(ERROR_997003);

        // Set channel to EDI 
        errors.clear();
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.EDI, CollectionSupport.list(equipment));
        assertThat(errors).isNotNull().hasSize(1).extracting(ValidationError::getCode).containsExactlyInAnyOrder(ERROR_997003);
    }    
    
    @Test
    @Disabled
    public void test_multipleDGS_ExplosiveCargoRule_channel(){
        DangerousGoods dgs1 = getDGSWithIMOCodeAndNetExplosiveWt(EXPLOSIVE_TYPE_IMO_CODE);
        DangerousGoods dgs2 = getDGSWithIMOCodeAndNetExplosiveWt(NON_EXPLOSIVE_TYPE_IMO_CODE);
        DangerousGoods dgs3 = getDangerousGoodWithTechnicalNameRequired();
        DangerousGoods dgs4 = getDangerousGoodWithSpecificUNDG(TARGET_UNDG_NUMBER);
        Equipment eq1 = getEquipmentWithFumigationDateTimeTypeAndAmount();
        Equipment eq2 = getEquipmentWithFumigationDateTimeTypeAndAmount();

        List<ValidationError> errors = new ArrayList<ValidationError>();
        
        when(dgsService.searchDGS(any())).thenReturn(Arrays.asList(DGSDetails.builder().technicalNameRequired(Boolean.FALSE).build()));
        
        dgsApiValidations.validate(CollectionSupport.list(dgs1, dgs2, dgs3, dgs4), errors, Channel.API, CollectionSupport.list(eq1, eq2));
        assertThat(errors).isNotNull().hasSize(0);

        dgs1.setNetNetWeight(null);
        dgs3.setTechnicalName(null);
        eq1.setFumigationTypeAndAmount(null);
        eq1.setFumigationTypeAndAmount(null);
        
        // this will trigger technical name required validation error ERROR_997008 for all the dgs elements
        when(dgsService.searchDGS(any())).thenReturn(Arrays.asList(DGSDetails.builder().technicalNameRequired(Boolean.TRUE).build()));
        
        errors.clear();
        dgsApiValidations.validate(CollectionSupport.list(dgs1, dgs2, dgs3, dgs4), errors, Channel.API, CollectionSupport.list(eq1, eq2));
        assertThat(errors).isNotNull().hasSize(6).extracting(ValidationError::getCode).contains(ERROR_997001, ERROR_997008, ERROR_997003);

        // Set channel to EDI 
        errors.clear();
        dgs1.setNetNetWeight(Weight.builder().weightValue("").build());
        dgsApiValidations.validate(CollectionSupport.list(dgs1, dgs2, dgs3, dgs4), errors, Channel.EDI, CollectionSupport.list(eq1, eq2));
        assertThat(errors).isNotNull().hasSize(6).extracting(ValidationError::getCode).contains(ERROR_997001, ERROR_997008, ERROR_997003);
    }
    
    @Disabled
    public void test_dgsEndOfHoldingCargoRule_channel(){
        DangerousGoods dgs = getDangerousGoodWithSpecificUNDGAndEndOfHoldingTime(EOH_CARGORULE_TARGET_UNDG_NUMBER_LIST.get((new Random().nextInt(EOH_CARGORULE_TARGET_UNDG_NUMBER_LIST.size()))));
        List<ValidationError> errors = new ArrayList<ValidationError>();
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.API, Collections.emptyList());
        assertThat(errors).isNotNull().hasSize(0);
        
        // set EndOfHolding time to null
        dgs.setEndOfHoldingTime(null);
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.API, Collections.emptyList());
        assertThat(errors).isNotNull().hasSize(1).extracting(ValidationError::getCode).containsExactlyInAnyOrder(ERROR_997004);

        // Set channel to EDI (no validations yet but will happen in next phase) 
        errors.clear();        
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.EDI, Collections.emptyList());
        assertThat(errors).isNotNull().hasSize(0);
    }
    
    @Disabled
    public void test_dgsFWClassificationCargoRule_channel(){
        DangerousGoods dgs = getDangerousGoodWithSpecificUNDGAndGeneralComments(FWC_CARGORULE_TARGET_UNDG_NUMBER_LIST.get((new Random().nextInt(FWC_CARGORULE_TARGET_UNDG_NUMBER_LIST.size()))));
        assertThat(dgs.getAdditionalInformation()).isNotNull();
        List<ValidationError> errors = new ArrayList<ValidationError>();
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.API, Collections.emptyList());
        assertThat(errors).isNotNull().hasSize(0);
        
        // No general comments
        dgs = getDangerousGoodWithSpecificUNDG(FWC_CARGORULE_TARGET_UNDG_NUMBER_LIST.get((new Random().nextInt(FWC_CARGORULE_TARGET_UNDG_NUMBER_LIST.size()))));
        assertThat(dgs.getAdditionalInformation()).isNullOrEmpty();
        errors.clear();
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.API, Collections.emptyList());
        assertThat(errors).isNotNull().hasSize(1).extracting(ValidationError::getCode).containsExactlyInAnyOrder(ERROR_997002);
        
        // EDI channel 
        errors.clear();
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.EDI, Collections.emptyList());
        assertThat(errors).isNotNull().hasSize(0);
    }
}
