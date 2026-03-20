package com.inttra.mercury.commercialentity.services;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityDao;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.util.Date;

import org.mybatis.guice.transactional.Transactional;

@Singleton
public class CommercialEntityService {

    private final CommercialEntityDao commercialEntityDao;

    @Inject
    public CommercialEntityService(CommercialEntityDao commercialEntityDao) {
        this.commercialEntityDao = commercialEntityDao;
    }

    public CommercialEntity getCommercialEntity(Integer commercialEntityId) {
        return commercialEntityDao.getCommercialEntity(commercialEntityId);
    }

    @Transactional
    public CommercialEntity createCommercialEntity(CommercialEntity commercialEntity,InttraPrincipal inttraPrincipal) {

        buildCommercialEntity(commercialEntity, inttraPrincipal);
        return commercialEntityDao.insertCommercialEntity(commercialEntity);
    }


    private void buildCommercialEntity(CommercialEntity commercialEntity, InttraPrincipal inttraPrincipal) {
        Date currentDate = new Date();
        commercialEntity.setId(null);
        commercialEntity.setCreatedBy(inttraPrincipal.calcFullName());
        commercialEntity.setUpdatedBy(inttraPrincipal.calcFullName());
        commercialEntity.setCreatedOn(currentDate);
        commercialEntity.setUpdatedOn(currentDate);


        if (commercialEntity.getAddresses() != null) {
            commercialEntity.getAddresses().forEach(address -> {
                address.setId(null);
                address.setCreatedBy(inttraPrincipal.calcFullName());
                address.setUpdatedBy(inttraPrincipal.calcFullName());
                address.setCreatedOn(currentDate);
                address.setUpdatedOn(currentDate);
            });
        }

        if (commercialEntity.getContacts() != null) {
            commercialEntity.getContacts().forEach(contact -> {
                contact.setId(null);
                contact.setCreatedBy(inttraPrincipal.calcFullName());
                contact.setUpdatedBy(inttraPrincipal.calcFullName());
                contact.setCreatedOn(currentDate);
                contact.setUpdatedOn(currentDate);
            });
        }
    }

}
