package com.inttra.mercury.dgs.persistence;

import com.inttra.mercury.dgs.model.DGSDetails;
import com.inttra.mercury.dgs.persistence.mapper.aurora.DGSMapper;

import com.google.inject.Inject;
import java.util.List;

public class DGSDao {
    
    @Inject
    private DGSMapper dgsMapper;
 
    public List<DGSDetails> searchDGS(String input){
        return dgsMapper.search("%" + input + "%");
    }

    public DGSDetails getDGSByUndgNumberAndVariant(String undg, String variant) {
        return dgsMapper.selectByUndgNumberAndVariant(undg, variant);
    }
}
