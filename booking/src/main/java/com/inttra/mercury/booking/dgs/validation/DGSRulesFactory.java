package com.inttra.mercury.booking.dgs.validation;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.dgs.service.DGSService;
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

@Singleton
public class DGSRulesFactory {

    private DGSService dgsService;
    
    private List<DGSCargoRule> dgsCargoRuleList = new ArrayList<>();
    private List<DGSEquipmentRule> dgsEquipmentRuleList = new ArrayList<>();
    
    private Map<String, DGSCargoRule> dgsCargoRuleMap = new HashMap<>();
    private Map<String, DGSEquipmentRule> dgsEquipmentRuleMap = new HashMap<>();

    @Inject
    protected DGSRulesFactory(DGSService dgsService){
        this.dgsService = dgsService;
//        initDGSCargoRules(); // TODO Enable all once PM approves.
        initSpecificCargoRules(); // temp enabling specific rules till PM reviews all additional DGS Rules with Carriers
        initDGSEquipmentRules();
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
    
    private void initDGSCargoRules(){
        // DGS Cargo Rules 
        DGSCargoRule eohCargoRule = new DGSEndOfHoldingRule();
        DGSCargoRule explosiveCargoRule = new DGSExplosiveCargoRule();
        DGSCargoRule fwclassCargoRule = new DGSFireworksClassification();
        DGSCargoRule medDangerPkGrpFlashTempRule = new DGSMedDangerPackingGrpFlashTempRule();
        DGSCargoRule minorDangerPkGrpFlashTempRule = new DGSMinorDangerPackingGrpFlashTempRule();
        DGSCargoRule minorDangerPkGrpFlashTempViscousRule = new DGSMinorDangerPackingGrpFlashTempViscousRule();
        DGSCargoRule techNameReqdRule = new DGSTechnicalNameReqdRule(dgsService);
        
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
        // DGS Equipment Rules (NOTE : Only one DGS equipment rule is enabled for now) 
        DGSEquipmentRule dgsEqFumigation = new DGSEquipmentFumigationRule(); // enable
        dgsEquipmentRuleList.add(dgsEqFumigation);
        dgsEquipmentRuleMap.put(DGSEquipmentFumigationRule.class.getCanonicalName(), dgsEqFumigation);
    }
    
    private void initSpecificCargoRules() {
        DGSCargoRule explosiveCargoRule = new DGSExplosiveCargoRule();
        DGSCargoRule techNameReqdRule = new DGSTechnicalNameReqdRule(dgsService);
        dgsCargoRuleList.add(explosiveCargoRule);
        dgsCargoRuleList.add(techNameReqdRule);
        dgsCargoRuleMap.put(DGSExplosiveCargoRule.class.getCanonicalName(), explosiveCargoRule);
        dgsCargoRuleMap.put(DGSTechnicalNameReqdRule.class.getCanonicalName(), techNameReqdRule);
    }
}
