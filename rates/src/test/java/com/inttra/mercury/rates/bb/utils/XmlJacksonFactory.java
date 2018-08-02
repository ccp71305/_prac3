package com.inttra.mercury.rates.bb.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.google.inject.Guice;
import com.inttra.mercury.rates.infrastructure.xml.XmlMapperModule;
import io.restassured.mapper.factory.Jackson2ObjectMapperFactory;

public class XmlJacksonFactory implements Jackson2ObjectMapperFactory {

    public ObjectMapper create(Class cls, String charset) {
        return Guice.createInjector(new XmlMapperModule()).getInstance(XmlMapper.class);
    }
}
