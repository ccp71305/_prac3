package com.inttra.mercury.booking.dgs.validation;

import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.util.CollectionSupport;
import org.junit.Before;
import org.junit.Test;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.inttra.mercury.booking.dgs.validation.DGSExplosiveCargoRule.ERROR_997001;
import static com.inttra.mercury.booking.dgs.validation.DGSFireworksClassification.ERROR_997002;
import static com.inttra.mercury.booking.dgs.validation.DGSExplosiveCargoRuleTest.EXPLOSIVE_TYPE_IMO_CODE;
import static com.inttra.mercury.booking.util.TestDataCreator.getDGSWithIMOCodeAndNetExplosiveWt;
import static org.assertj.core.api.Assertions.assertThat;

public class DGSApiValidationsTest {
    
    private DGSApiValidations dgsApiValidations;

    @Before
    public void setUp() {
        dgsApiValidations = new DGSApiValidations();
    }

    @Test
    public void test_dgsExplosiveCargoRule_Channel() {
        DangerousGoods dgs = getDGSWithIMOCodeAndNetExplosiveWt(EXPLOSIVE_TYPE_IMO_CODE);
        dgs.setNetNetWeight(null);
        // Net Net weight not specified
        List<ValidationError> errors = new ArrayList<ValidationError>();
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.API, Collections.emptyList());
        assertThat(errors.size()).isEqualTo(1);
        assertThat(errors.get(0).getCode()).isEqualTo(ERROR_997001);
        
        // Set channel to EDI (no validations yet but will happen in next phase) 
        errors.clear();
        dgs.setNetNetWeight(Weight.builder().weightValue("").build());
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.EDI, Collections.emptyList());
        assertThat(errors.size()).isEqualTo(0);
    }
    
    @Test
    public void testFireworkClassificationDGSRule_Success() {
        // undg number in firework classification list and general comments is entered 
        DangerousGoods dgs = new DangerousGoods();
        dgs.setCode("21");
        dgs.setUndgNumber("0334");
        dgs.setShippingName("shippingName");
        dgs.setAdditionalInformation("General comments has Firework classification"); // general comment
        List<ValidationError> errors = new ArrayList<ValidationError>();
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.API, Collections.emptyList());
        assertThat(errors.size()).isEqualTo(0);

        // undg number NOT in firework classification list and general comments not entered 
        dgs.setUndgNumber("9999");
        dgs.setAdditionalInformation(""); // general comment
        errors = new ArrayList<ValidationError>();
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.API, Collections.emptyList());
        assertThat(errors.size()).isEqualTo(0);
    }

    @Test
    public void testFireworkClassificationDGSRule_Fail() {
        // undg number in firework classification list and general comments is null 
        DangerousGoods dgs = new DangerousGoods();
        dgs.setCode("21");
        dgs.setUndgNumber("0334");
        dgs.setShippingName("shippingName");
        dgs.setAdditionalInformation(null);
        List<ValidationError> errors = new ArrayList<ValidationError>();
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.API, Collections.emptyList());
        assertThat(errors.size()).isEqualTo(1);
        assertThat(errors.get(0).getCode()).isEqualTo(ERROR_997002);
        
        // check for other undg numbers in list and assert 
        errors.clear();
        dgs.setUndgNumber("0333");
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.API, Collections.emptyList());
        assertThat(errors.size()).isEqualTo(1);
        assertThat(errors.get(0).getCode()).isEqualTo(ERROR_997002);

        errors.clear();
        dgs.setUndgNumber("0335");
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.API, Collections.emptyList());
        assertThat(errors.size()).isEqualTo(1);
        assertThat(errors.get(0).getCode()).isEqualTo(ERROR_997002);

        errors.clear();
        dgs.setUndgNumber("0336");
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.API, Collections.emptyList());
        assertThat(errors.size()).isEqualTo(1);
        assertThat(errors.get(0).getCode()).isEqualTo(ERROR_997002);

        errors.clear();
        dgs.setUndgNumber("0337");
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.API, Collections.emptyList());
        assertThat(errors.size()).isEqualTo(1);
        assertThat(errors.get(0).getCode()).isEqualTo(ERROR_997002);
        
        // Not API channel, no validations for now. to change later
        errors.clear();
        dgsApiValidations.validate(CollectionSupport.list(dgs), errors, Channel.EDI, Collections.emptyList());
        assertThat(errors.size()).isEqualTo(0);
    }
}
