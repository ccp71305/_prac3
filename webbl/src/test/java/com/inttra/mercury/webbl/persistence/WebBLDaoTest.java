package com.inttra.mercury.webbl.persistence;

import com.inttra.mercury.webbl.model.BLDocumentDetails;
import com.inttra.mercury.webbl.model.Reference;
import com.inttra.mercury.webbl.model.WebBLProcessRequest;
import com.inttra.mercury.webbl.model.WebBLTransactionParty;
import com.inttra.mercury.webbl.model.schema.BlCrossReferenceType;
import com.inttra.mercury.webbl.model.schema.CommentsType;
import com.inttra.mercury.webbl.model.schema.EquipmentType;
import com.inttra.mercury.webbl.model.schema.LetterOfCreditType;
import com.inttra.mercury.webbl.model.schema.SailingType;
import com.inttra.mercury.webbl.model.types.ReferenceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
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
    void getBlCrossReferenceType_shouldReturnCrossReferenceType_whenDocumentDetailsAndPartiesAreValid() {
        Integer blNumber = 1;
        BLDocumentDetails documentDetails = new BLDocumentDetails();
        List<WebBLTransactionParty> parties = List.of(new WebBLTransactionParty());
        BlCrossReferenceType expectedCrossReferenceType = new BlCrossReferenceType();

        when(mapper.getBLDocumentDetails(blNumber)).thenReturn(documentDetails);
        when(mapper.getWebBLTransactionParties(blNumber)).thenReturn(parties);
        when(mapper.getBlSailing(blNumber)).thenReturn(new SailingType());
        when(mapper.getLetterOfCredit(blNumber)).thenReturn(new LetterOfCreditType());
        List<EquipmentType> equipmentTypes = List.of(new EquipmentType());
        when(mapper.getEquipments(blNumber)).thenReturn(equipmentTypes);
        List<Reference> references = List.of(Reference.builder().referenceType(ReferenceType.ShipperReferenceNumber).referenceValue("test").build());
        when(mapper.getWebBLReferences(blNumber)).thenReturn(references);
        when(mapper.getEmailNotifications(blNumber)).thenReturn(new ArrayList<>());
        CommentsType commentsType = new CommentsType();
        when(mapper.getBLComments(blNumber)).thenReturn(commentsType);

        BlCrossReferenceType result = dao.getBlCrossReferenceType(blNumber);

        assertThat(result).isNotNull();
        assertThat(result.getControl()).isNotNull();
        assertThat(result.getDocument()).isNotNull();
        assertThat(result.getSailing()).isNotNull();
        assertThat(result.getLetterOfCredit()).isNotNull();
        assertThat(result.getEquipment()).containsAll(equipmentTypes);
        assertThat(result.getReferences()).isNotNull();
        assertThat(result.getComments()).isNull();

        commentsType.setValue("Test Comment");
        when(mapper.getBLComments(blNumber)).thenReturn(commentsType);
        result = dao.getBlCrossReferenceType(blNumber);
        assertThat(result.getComments()).isNotNull().extracting("value").isEqualTo("Test Comment");
    }
}