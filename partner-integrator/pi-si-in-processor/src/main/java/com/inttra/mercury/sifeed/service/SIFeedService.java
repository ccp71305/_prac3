/**
 * 
 */

package com.inttra.mercury.sifeed.service;

import com.google.inject.Inject;
import com.inttra.mercury.common.exception.EDataSupplementationException;
import com.inttra.mercury.sifeed.dao.CIntegratorDao;
import com.inttra.mercury.sifeed.util.CSIBuilderVO;
import com.inttra.mercury.sifeed.util.CSIPackageDescVO;

/**
 * @author gva002
 */
public class SIFeedService {

    private CIntegratorDao integratorDao;
    @Inject
    public SIFeedService(CIntegratorDao integratorDao){
        this.integratorDao = integratorDao;
    }

    public void getSIDetails(CSIBuilderVO csiBuilderVO) throws EDataSupplementationException {

        integratorDao.getSIDetails(csiBuilderVO);
    }
    
    public CSIPackageDescVO getPckgDetails(String sid, String code) throws EDataSupplementationException {
    
        return integratorDao.getPackageTypeDescription(sid, code);
    }
    
}
