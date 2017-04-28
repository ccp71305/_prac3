package com.inttra.mercury.geography.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationFunction;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.mapper.aurora.GeographyMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import org.mybatis.guice.transactional.Transactional;

import java.io.IOException;
import java.util.Date;
import java.util.List;

/**
 * {@inheritDoc}
 */
@Singleton
public class GeographyDao {

    @Inject
    private GeographyMapper mapper;

    public List<Geography> getAllGeography() throws IOException {
        return mapper.selectAll();
    }

    public List<Geography> getGeography(Geography geography) throws IOException {
        return mapper.select(geography);
    }
}