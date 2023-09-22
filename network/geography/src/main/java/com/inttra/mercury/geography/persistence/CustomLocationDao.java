package com.inttra.mercury.geography.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.persistence.mapper.aurora.CustomLocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CustomLocationMapperReadOnly;
import org.apache.ibatis.exceptions.PersistenceException;
import org.mybatis.guice.transactional.Transactional;

import java.io.IOException;
import java.util.List;

@Singleton
public class CustomLocationDao {

    @Inject
    CustomLocationMapper mapper;

    @Inject
    CustomLocationMapperReadOnly readOnlyMapper;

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
        return readOnlyMapper.select(unlocCode);
    }

    public CustomLocation getCustomLocationIgnoreStatus(String unlocCode) {
        return readOnlyMapper.selectIgnoreStatus(unlocCode);
    }

    public List<CustomLocation> selectAllCustomLocations() {
        return readOnlyMapper.selectAll();
    }

    public List<CustomLocation> selectCustomLocationsByName(String standardName) {
        return readOnlyMapper.selectCustomLocationsByName(standardName);
    }

    public int getLocIdentifierCount(String unLocCode) {
        return mapper.getLocIdentifierCount(unLocCode);
    }

    public int getCustomLocationCount(String unLocCode) {
        return mapper.getCustomLocationCount(unLocCode);
    }

    public List<CustomLocation> getByCountryId(int countryId) {
        return readOnlyMapper.getByCountryId(countryId);
    }

    public List<CustomLocation> getBySubDivisionId(int subDivisionId) {
        return readOnlyMapper.getBySubDivisionId(subDivisionId);
    }

    public int deleteCustomLocations(int id) {
        return mapper.deleteCustomLocations(id);
    }
}
