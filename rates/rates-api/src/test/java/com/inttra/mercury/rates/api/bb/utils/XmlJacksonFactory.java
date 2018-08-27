package com.inttra.mercury.rates.api.bb.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.google.inject.Guice;
import com.inttra.mercury.rates.api.infrastructure.xml.XmlMapperModule;
import io.restassured.mapper.factory.Jackson2ObjectMapperFactory;

public class XmlJacksonFactory implements Jackson2ObjectMapperFactory {

    public ObjectMapper create(Class cls, String charset) {
        return Guice.createInjector(new XmlMapperModule()).getInstance(XmlMapper.class);
    }
}
