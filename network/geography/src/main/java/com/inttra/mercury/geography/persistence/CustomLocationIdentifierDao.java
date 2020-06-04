package com.inttra.mercury.geography.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.CustomLocationIdentifier;
import com.inttra.mercury.geography.model.PartnerCustomLocationMapping;
import com.inttra.mercury.geography.persistence.mapper.aurora.CustomLocationIdentifierMapper;
import org.mybatis.guice.transactional.Transactional;

import java.io.IOException;

@Singleton
public class CustomLocationIdentifierDao {

    @Inject
    CustomLocationIdentifierMapper mapper;

    @Transactional
    public int addCustomLocationIdentifier(CustomLocationIdentifier customLocationIdentifier) throws IOException {
        return mapper.insert(customLocationIdentifier);
    }

    public CustomLocationIdentifier getCustomLocationIdentifierById(int id) throws IOException {
        return mapper.selectById(id);
    }

    @Transactional
    public int updateCustomLocationIdentifier(CustomLocationIdentifier customLocationIdentifier) throws IOException {
        return mapper.update(customLocationIdentifier);
    }

    @Transactional
    public int deleteCustomLocationIdentifier(int id) throws IOException {
        return mapper.delete(id);
    }

    public CustomLocationIdentifier selectCustomLocationIdentifier(CustomLocationIdentifier customLocationIdentifier) {
        return mapper.select(customLocationIdentifier);
    }

}
