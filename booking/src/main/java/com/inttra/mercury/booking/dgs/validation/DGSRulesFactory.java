package com.inttra.mercury.booking.dgs.validation;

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
    
    private DGSExplosiveCargoRule dgsExplosiveCargoRule;
    private DGSEquipmentRule dgsEquipmentRule;
    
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
        dgsExplosiveCargoRule = new DGSExplosiveCargoRule();
        dgsCargoRuleList.add(dgsExplosiveCargoRule);
        dgsCargoRuleMap.put(DGSExplosiveCargoRule.class.getCanonicalName(), dgsExplosiveCargoRule);
        
        dgsCargoRuleList.add(new DGSFireworksClassification());
        
        dgsEquipmentRule = new DGSEquipmentFumigationRule();
        dgsEquipmentRuleList.add(dgsEquipmentRule);
        dgsEquipmentRuleMap.put(DGSEquipmentFumigationRule.class.getCanonicalName(), dgsEquipmentRule);        
    }
}
