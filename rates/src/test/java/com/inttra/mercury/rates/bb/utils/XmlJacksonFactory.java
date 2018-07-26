package com.inttra.mercury.rates.bb.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import io.restassured.mapper.factory.Jackson2ObjectMapperFactory;

public class XmlJacksonFactory implements Jackson2ObjectMapperFactory {

    public ObjectMapper create(Class cls, String charset) {
        XmlMapper xmlMapper = new XmlMapper();
        xmlMapper.findAndRegisterModules();
        return xmlMapper;
    }
}
