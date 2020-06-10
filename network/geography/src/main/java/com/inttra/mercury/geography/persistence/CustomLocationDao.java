package com.inttra.mercury.geography.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.persistence.mapper.aurora.CustomLocationMapper;
import org.mybatis.guice.transactional.Transactional;

import java.io.IOException;

@Singleton
public class CustomLocationDao {

    @Inject
    CustomLocationMapper mapper;

    @Transactional
    public int addCustomLocation(CustomLocation customLocation) throws IOException {
        return mapper.insert(customLocation);
    }

    public CustomLocation getCustomLocationById(int id) throws IOException {
        return mapper.selectById(id);
    }

    @Transactional
    public int updateCustomLocation(CustomLocation customLocation) throws IOException {
        return mapper.update(customLocation);
    }

    @Transactional
    public int deleteCustomLocation(CustomLocation customLocation) throws IOException {
        return mapper.delete(customLocation);
    }

    public CustomLocation selectCustomLocation(CustomLocation customLocation) {
        return mapper.select(customLocation);
    }

    public int selectUnlocCodeFromLocIdentifier(String unLocCode) {
        return mapper.selectUnlocCodeFromLocIdentifier(unLocCode);
    }

    public int selectUnlocCodeFromCustomLocation(String unLocCode) {
        return mapper.selectUnlocCodeFromCustomLocation(unLocCode);
    }
}
