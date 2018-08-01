package com.inttra.mercury.rates.infrastructure.xml;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.jaxrs.xml.JacksonXMLProvider;
import com.google.inject.AbstractModule;

public class XmlMapperModule extends AbstractModule {
    @Override
    protected void configure() {
        JacksonXMLProvider provider = new JacksonXMLProvider();
        XmlMapper xmlMapper = new XmlMapper();
        xmlMapper.findAndRegisterModules();
        provider.setMapper(xmlMapper);

        bind(JacksonXMLProvider.class).toInstance(provider);
        bind(XmlMapper.class).toInstance(xmlMapper);
    }
}
