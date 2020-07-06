package com.inttra.mercury.geography.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.persistence.mapper.aurora.CustomLocationMapper;
import org.apache.ibatis.exceptions.PersistenceException;
import org.mybatis.guice.transactional.Transactional;

import java.io.IOException;
import java.util.List;

@Singleton
public class CustomLocationDao {

    @Inject
    CustomLocationMapper mapper;

    @Transactional
    public int addCustomLocation(CustomLocation customLocation) {
        return mapper.insert(customLocation);
    }

    public CustomLocation getCustomLocationById(int id) {
        return mapper.selectById(id);
    }

    @Transactional
    public int updateCustomLocation(CustomLocation customLocation) {
        return mapper.update(customLocation);
    }

    @Transactional
    public int deleteCustomLocation(int id, String lastModifiedBy) {
        return mapper.delete(id, lastModifiedBy);
    }

    public CustomLocation selectCustomLocation(String unlocCode) {
        return mapper.select(unlocCode);
    }

    public CustomLocation getCustomLocationIgnoreStatus(String unlocCode) {
        return mapper.selectIgnoreStatus(unlocCode);
    }


    public List<CustomLocation> selectAllCustomLocations() {
        return mapper.selectAll();
    }

    public int getLocIdentifierCount(String unLocCode) {
        return mapper.getLocIdentifierCount(unLocCode);
    }

    public int getCustomLocationCount(String unLocCode) {
        return mapper.getCustomLocationCount(unLocCode);
    }
}
