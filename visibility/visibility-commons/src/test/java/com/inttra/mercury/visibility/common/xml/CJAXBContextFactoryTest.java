package com.inttra.mercury.visibility.common.xml;

import jakarta.xml.bind.JAXBException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CJAXBContextFactoryTest {

    @Test
    void getJAXBContext() throws JAXBException {
        assertThat(CJAXBContextFactory.getJAXBContext(CJAXBContextFactory.CONTEXT_PATH)).isNotNull();
    }

    @Test
    void getPartnerIntJAXBContext() throws JAXBException {
        assertThat(CJAXBContextFactory.getPartnerIntJAXBContext()).isNotNull();
    }
}