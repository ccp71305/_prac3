package com.inttra.mercury.webbl.persistence;
import com.inttra.mercury.webbl.model.WebBLProcessRequest;
import com.inttra.mercury.webbl.model.schema.BlCrossReferenceType;
import com.inttra.mercury.webbl.util.FileUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


class WebBLDaoTest {

    private WebBLDao dao;
    private WebBLMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = mock(WebBLMapper.class);
        dao = new WebBLDao();
        dao.mapper = mapper;
    }

    @Test
    void loadRetryRequests_shouldReturnList() {
        List<WebBLProcessRequest> expected = List.of(new WebBLProcessRequest());
        when(mapper.getWebBLProcessRequests()).thenReturn(expected);
        assertThat(dao.loadRetryRequests()).isEqualTo(expected);
    }

    @Test
    void updateWebBLProcessRequests_shouldDelegateToMapper() {
        List<WebBLProcessRequest> reqs = List.of(new WebBLProcessRequest());
        dao.updateWebBLProcessRequests(reqs, "DONE");
        verify(mapper).updateWebBLProcessRequests(reqs, "DONE");
    }

    @Test
    void purgeWebBLProcessRequests_shouldReturnValue() {
        when(mapper.purgeWebBLProcessRequests()).thenReturn(5);
        assertThat(dao.purgeWebBLProcessRequests()).isEqualTo(5);
    }

    @Test
    void getBlCrossReferenceType_shouldReturnNull_whenBlNumberIsNull() {
        assertThat(dao.getBlCrossReferenceType(null)).isNull();
    }

    @Test
    void getBlCrossReferenceType_shouldReturnNull_whenXmlPayloadIsNull() {
        when(mapper.getBlCrossReferenceType(1)).thenReturn(null);
        assertThat(dao.getBlCrossReferenceType(1)).isNull();
    }

    @Test
    void getBlCrossReferenceType_shouldReturnNull_whenXmlPayloadIsEmpty() {
        when(mapper.getBlCrossReferenceType(1)).thenReturn("");
        assertThat(dao.getBlCrossReferenceType(1)).isNull();
    }

    @Test
    void getBlCrossReferenceType_shouldReturnCrossReferenceType_whenXmlPayloadIsValid() {
        String xml = "<xml/>";
        BlCrossReferenceType crossRef = new BlCrossReferenceType();
        when(mapper.getBlCrossReferenceType(1)).thenReturn(xml);
        try (MockedStatic<FileUtils> utils = mockStatic(FileUtils.class)) {
            utils.when(() -> FileUtils.unmarshalBlCrossReferenceType(xml)).thenReturn(crossRef);
            assertThat(dao.getBlCrossReferenceType(1)).isSameAs(crossRef);
        }
    }

    @Test
    void getBlCrossReferenceType_shouldReturnNull_whenUnmarshalThrowsException() {
        String xml = "<xml/>";
        when(mapper.getBlCrossReferenceType(1)).thenReturn(xml);
        try (MockedStatic<FileUtils> utils = mockStatic(FileUtils.class)) {
            utils.when(() -> FileUtils.unmarshalBlCrossReferenceType(xml)).thenThrow(new RuntimeException("fail"));
            assertThat(dao.getBlCrossReferenceType(1)).isNull();
        }
    }
}