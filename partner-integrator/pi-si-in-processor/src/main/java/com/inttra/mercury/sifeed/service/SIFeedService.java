/**
 *
 */

package com.inttra.mercury.sifeed.service;

import com.google.inject.Inject;
import com.inttra.mercury.common.exception.EDataSupplementationException;
import com.inttra.mercury.common.vo.SI;
import com.inttra.mercury.sifeed.dao.CIntegratorDao;
import com.inttra.mercury.sifeed.dao.SIDao;
import com.inttra.mercury.sifeed.util.CSIBuilderVO;
import com.inttra.mercury.sifeed.util.CSIPackageDescVO;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @author gva002
 */
@Slf4j
public class SIFeedService {

    private CIntegratorDao integratorDao;
    private SIDao siDao;

    @Inject
    public SIFeedService(CIntegratorDao integratorDao, SIDao siDao) {
        this.integratorDao = integratorDao;
        this.siDao = siDao;
    }

    public void getSIDetails(CSIBuilderVO csiBuilderVO) throws EDataSupplementationException {

        integratorDao.getSIDetails(csiBuilderVO);
    }

    public CSIPackageDescVO getPckgDetails(String sid, String code) throws EDataSupplementationException {

        return integratorDao.getPackageTypeDescription(sid, code);
    }

    public void save(SI si) {
        siDao.save(si);
        log.info("Save SI with Id :" + si.getId());
    }

    public List<SI> findByInttraReferenceNumber(String inttraReferenceNumber) {
        return siDao.findByInttraReferenceNumber(inttraReferenceNumber);
    }

}
