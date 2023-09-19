package com.inttra.mercury.dgs.persistence;

import com.inttra.mercury.dgs.model.DGSDetails;
import com.inttra.mercury.dgs.persistence.mapper.aurora.DGSMapper;

import com.google.inject.Inject;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.exceptions.TooManyResultsException;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.List;

public class DGSDao {
    
    @Inject
    private DGSMapper dgsMapper;
 
    public List<DGSDetails> searchDGS(String input){
        return dgsMapper.search("%" + input + "%");
    }

    public DGSDetails getDGSByUndgNumberAndVariant(String undg, String variant) {
        try {
            if (StringUtils.isEmpty(variant)) {
                return dgsMapper.selectByUndgNumber(undg);
            } else {
                return dgsMapper.selectByUndgNumberAndVariant(undg, variant);
            }
        }catch (TooManyResultsException e) {
            throw new WebApplicationException("Multiple rows found for UNDG Number : "+undg,
                    Response.Status.BAD_REQUEST);
        }
    }

    public int updateStatus(String imdg, String status){
        return dgsMapper.updateActiveStatus(imdg,status);
    }

    public int getStatusCount(String status) {
        return dgsMapper.getStatusCount(status);
    }
}
