package com.inttra.mercury.common.handler;

import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.common.util.CMessageContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class CFeedHandlerTest {

    private final DummyFeedHandler feedHandler = new DummyFeedHandler();

    @Test
    void testProcess() throws EException {
        CMessageContext messageContext = mock(CMessageContext.class);
        assertDoesNotThrow(() -> feedHandler.process(messageContext));
    }

    @Test
    void testUnmarshalPayloadToObject() throws Exception {
        String xml = "<TestObject></TestObject>";
        assertThrows(Exception.class, () -> feedHandler.unmarshalPayloadToObject(xml, Object.class, "com.example"));
    }

    @Test
    void testMarshalAnnotatedObject() throws EException {
        ExportSEPartInt annotatedObject = new ExportSEPartInt();
        String result = feedHandler.marshalAnnotatedObject(annotatedObject);
        assertNotNull(result);
    }

    @Test
    void testGenerateGUID() {
        String guid = feedHandler.generateGUID();
        assertNotNull(guid);
        assertFalse(guid.isEmpty());
    }

    @Test
    void testGetHeader() {
        CMessageContext messageContext = mock(CMessageContext.class);
        ExportCoreHeaderType header = feedHandler.getHeader(messageContext);
        assertNotNull(header);
        assertNotNull(header.getPayloadId());
    }

    private static  class DummyFeedHandler extends CFeedHandler {
        @Override
        public void processMessage(CMessageContext messageContext) throws EException {
            // Dummy implementation
        }
    }
}