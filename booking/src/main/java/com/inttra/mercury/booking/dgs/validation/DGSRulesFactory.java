package com.inttra.mercury.booking.dgs.validation;

import com.inttra.mercury.booking.dgs.validation.cargo.DGSCargoRule;
import com.inttra.mercury.booking.dgs.validation.cargo.DGSEndOfHoldingRule;
import com.inttra.mercury.booking.dgs.validation.cargo.DGSExplosiveCargoRule;
import com.inttra.mercury.booking.dgs.validation.cargo.DGSFireworksClassification;
import com.inttra.mercury.booking.dgs.validation.cargo.DGSMedDangerPackingGrpFlashTempRule;
import com.inttra.mercury.booking.dgs.validation.cargo.DGSMinorDangerPackingGrpFlashTempRule;
import com.inttra.mercury.booking.dgs.validation.cargo.DGSMinorDangerPackingGrpFlashTempViscousRule;
import com.inttra.mercury.booking.dgs.validation.cargo.DGSTechnicalNameReqdRule;
import com.inttra.mercury.booking.dgs.validation.equipment.DGSEquipmentFumigationRule;
import com.inttra.mercury.booking.dgs.validation.equipment.DGSEquipmentRule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class DGSRulesFactory {
    
    private List<DGSCargoRule> dgsCargoRuleList = new ArrayList<>();
    private List<DGSEquipmentRule> dgsEquipmentRuleList = new ArrayList<>();
    
    private Map<String, DGSCargoRule> dgsCargoRuleMap = new HashMap<>();
    private Map<String, DGSEquipmentRule> dgsEquipmentRuleMap = new HashMap<>();
    
    public static final DGSRulesFactory instance = new DGSRulesFactory(); 
    
    public static DGSRulesFactory getInstance(){        
        return instance;        
    }
    
    public Stream<DGSCargoRule> getDgsRuleList() {
        return dgsCargoRuleList.stream();
    }
    
    public Stream<DGSEquipmentRule> getDgsEquipmentRuleList() {
        return dgsEquipmentRuleList.stream();
    }
    
    public Map<String, DGSCargoRule> getDgsCargoRuleMap(){
        return Collections.unmodifiableMap(dgsCargoRuleMap);
    }
    
    public Map<String, DGSEquipmentRule> getDgsEquipmentRuleMap(){
        return Collections.unmodifiableMap(dgsEquipmentRuleMap);
    }
    
    private DGSRulesFactory(){
        initDGSCargoRules();
        initDGSEquipmentRules();
    }
    
    private void initDGSCargoRules(){
        // DGS Cargo Rules 
        DGSCargoRule eohCargoRule = new DGSEndOfHoldingRule();
        DGSCargoRule explosiveCargoRule = new DGSExplosiveCargoRule();
        DGSCargoRule fwclassCargoRule = new DGSFireworksClassification();
        DGSCargoRule medDangerPkGrpFlashTempRule = new DGSMedDangerPackingGrpFlashTempRule();
        DGSCargoRule minorDangerPkGrpFlashTempRule = new DGSMinorDangerPackingGrpFlashTempRule();
        DGSCargoRule minorDangerPkGrpFlashTempViscousRule = new DGSMinorDangerPackingGrpFlashTempViscousRule();
        DGSCargoRule techNameReqdRule = new DGSTechnicalNameReqdRule();
        
        dgsCargoRuleList.add(explosiveCargoRule);
        dgsCargoRuleList.add(eohCargoRule);
        dgsCargoRuleList.add(fwclassCargoRule);
        dgsCargoRuleList.add(medDangerPkGrpFlashTempRule);
        dgsCargoRuleList.add(minorDangerPkGrpFlashTempRule);
        dgsCargoRuleList.add(minorDangerPkGrpFlashTempViscousRule);
        dgsCargoRuleList.add(techNameReqdRule);
        
        dgsCargoRuleMap.put(DGSEndOfHoldingRule.class.getCanonicalName(), eohCargoRule);
        dgsCargoRuleMap.put(DGSExplosiveCargoRule.class.getCanonicalName(), explosiveCargoRule);
        dgsCargoRuleMap.put(DGSFireworksClassification.class.getCanonicalName(), fwclassCargoRule);
        dgsCargoRuleMap.put(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName(), medDangerPkGrpFlashTempRule);
        dgsCargoRuleMap.put(DGSMinorDangerPackingGrpFlashTempRule.class.getCanonicalName(), minorDangerPkGrpFlashTempRule);
        dgsCargoRuleMap.put(DGSMinorDangerPackingGrpFlashTempViscousRule.class.getCanonicalName(), minorDangerPkGrpFlashTempViscousRule);
        dgsCargoRuleMap.put(DGSTechnicalNameReqdRule.class.getCanonicalName(), techNameReqdRule);
        
    }
    
    private void initDGSEquipmentRules(){
        // DGS Equipment Rules 
        DGSEquipmentRule dgsEqFumigation = new DGSEquipmentFumigationRule();
        dgsEquipmentRuleList.add(dgsEqFumigation);
        dgsEquipmentRuleMap.put(DGSEquipmentFumigationRule.class.getCanonicalName(), dgsEqFumigation);
    }
}
