package com.inttra.mercury.rates.integrationtests.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.google.inject.Guice;
import com.inttra.mercury.rates.commons.infrastructure.xml.XmlMapperModule;
import io.restassured.mapper.factory.Jackson2ObjectMapperFactory;

import java.lang.reflect.Type;

public class XmlJacksonFactory implements Jackson2ObjectMapperFactory {
    @Override
    public ObjectMapper create(Type type, String s) {
        return Guice.createInjector(new XmlMapperModule()).getInstance(XmlMapper.class);
    }
}
