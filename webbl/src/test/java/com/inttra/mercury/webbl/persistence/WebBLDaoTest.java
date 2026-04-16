package com.inttra.mercury.webbl.persistence;

import com.inttra.mercury.webbl.model.BLDocumentDetails;
import com.inttra.mercury.webbl.model.ProcessRequest;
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
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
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

    // --- loadRetryRequests ---

    @Test
    void loadRetryRequests_shouldReturnList() {
        List<WebBLProcessRequest> expected = List.of(new WebBLProcessRequest());
        when(mapper.getWebBLProcessRequests()).thenReturn(expected);
        assertThat(dao.loadRetryRequests()).isEqualTo(expected);
    }

    // --- claimAndLoadRequests ---

    @Test
    void claimAndLoadRequests_shouldLockSelectAndUpdateToInProcessing() {
        List<WebBLProcessRequest> locked = List.of(
                WebBLProcessRequest.builder().webBLFeedId(1).blId(100).build(),
                WebBLProcessRequest.builder().webBLFeedId(2).blId(200).build()
        );
        when(mapper.selectForClaimWebBLProcessRequests()).thenReturn(locked);

        List<WebBLProcessRequest> result = dao.claimAndLoadRequests();

        assertThat(result).isEqualTo(locked);
        verify(mapper).selectForClaimWebBLProcessRequests();
        verify(mapper).updateWebBLProcessRequests(locked, ProcessRequest.IN_PROCESSING.name());
    }

    @Test
    void claimAndLoadRequests_shouldReturnSingleRow_whenOneRowLocked() {
        List<WebBLProcessRequest> locked = List.of(
                WebBLProcessRequest.builder().webBLFeedId(99).blId(999).build()
        );
        when(mapper.selectForClaimWebBLProcessRequests()).thenReturn(locked);

        List<WebBLProcessRequest> result = dao.claimAndLoadRequests();

        assertThat(result).hasSize(1).isEqualTo(locked);
        verify(mapper).updateWebBLProcessRequests(locked, ProcessRequest.IN_PROCESSING.name());
    }

    @Test
    void claimAndLoadRequests_shouldReturnEmptyList_whenNoRowsAvailable() {
        when(mapper.selectForClaimWebBLProcessRequests()).thenReturn(List.of());

        List<WebBLProcessRequest> result = dao.claimAndLoadRequests();

        assertThat(result).isEmpty();
        verify(mapper).selectForClaimWebBLProcessRequests();
        verify(mapper, never()).updateWebBLProcessRequests(anyList(), anyString());
    }

    @Test
    void claimAndLoadRequests_shouldReturnEmptyList_whenNullReturned() {
        when(mapper.selectForClaimWebBLProcessRequests()).thenReturn(null);

        List<WebBLProcessRequest> result = dao.claimAndLoadRequests();

        assertThat(result).isEmpty();
        verify(mapper).selectForClaimWebBLProcessRequests();
        verify(mapper, never()).updateWebBLProcessRequests(anyList(), anyString());
    }

    @Test
    void claimAndLoadRequests_shouldBatchUpdatesInChunksOf1000_whenOver1000Rows() {
        int totalRows = 2500;
        List<WebBLProcessRequest> locked = IntStream.rangeClosed(1, totalRows)
                .mapToObj(i -> WebBLProcessRequest.builder().webBLFeedId(i).blId(i + 100).build())
                .collect(Collectors.toList());
        when(mapper.selectForClaimWebBLProcessRequests()).thenReturn(locked);

        List<WebBLProcessRequest> result = dao.claimAndLoadRequests();

        assertThat(result).hasSize(totalRows);
        // 2500 rows → 3 batches: 1000 + 1000 + 500
        verify(mapper, times(3)).updateWebBLProcessRequests(anyList(), anyString());
    }

    @Test
    void claimAndLoadRequests_shouldCallUpdateOnce_whenExactly1000Rows() {
        List<WebBLProcessRequest> locked = IntStream.rangeClosed(1, 1000)
                .mapToObj(i -> WebBLProcessRequest.builder().webBLFeedId(i).blId(i + 100).build())
                .collect(Collectors.toList());
        when(mapper.selectForClaimWebBLProcessRequests()).thenReturn(locked);

        List<WebBLProcessRequest> result = dao.claimAndLoadRequests();

        assertThat(result).hasSize(1000);
        verify(mapper, times(1)).updateWebBLProcessRequests(anyList(), anyString());
    }

    // --- updateWebBLProcessRequests ---

    @Test
    void updateWebBLProcessRequests_shouldDelegateToMapper() {
        List<WebBLProcessRequest> reqs = List.of(new WebBLProcessRequest());
        dao.updateWebBLProcessRequests(reqs, "DONE");
        verify(mapper).updateWebBLProcessRequests(reqs, "DONE");
    }

    @Test
    void updateWebBLProcessRequests_shouldBatchUpdatesInChunksOf1000_whenOver1000Rows() {
        int totalRows = 1500;
        List<WebBLProcessRequest> reqs = IntStream.rangeClosed(1, totalRows)
                .mapToObj(i -> WebBLProcessRequest.builder().webBLFeedId(i).blId(i).build())
                .collect(Collectors.toList());

        dao.updateWebBLProcessRequests(reqs, "COMPLETED");

        // 1500 rows → 2 batches: 1000 + 500
        verify(mapper, times(2)).updateWebBLProcessRequests(anyList(), anyString());
    }

    // --- purgeWebBLProcessRequests ---

    @Test
    void purgeWebBLProcessRequests_shouldReturnValue() {
        when(mapper.purgeWebBLProcessRequests()).thenReturn(5);
        assertThat(dao.purgeWebBLProcessRequests()).isEqualTo(5);
    }

    // --- getBlCrossReferenceType ---

    @Test
    void getBlCrossReferenceType_shouldReturnNull_whenBlNumberIsNull() {
        assertThat(dao.getBlCrossReferenceType(null)).isNull();
    }

    @Test
    void getBlCrossReferenceType_shouldReturnNull_whenDocumentDetailsIsNull() {
        Integer blNumber = 1;
        when(mapper.getBLDocumentDetails(blNumber)).thenReturn(null);
        when(mapper.getWebBLTransactionParties(blNumber)).thenReturn(List.of(new WebBLTransactionParty()));

        assertThat(dao.getBlCrossReferenceType(blNumber)).isNull();
    }

    @Test
    void getBlCrossReferenceType_shouldReturnNull_whenPartiesIsNull() {
        Integer blNumber = 1;
        when(mapper.getBLDocumentDetails(blNumber)).thenReturn(new BLDocumentDetails());
        when(mapper.getWebBLTransactionParties(blNumber)).thenReturn(null);

        assertThat(dao.getBlCrossReferenceType(blNumber)).isNull();
    }

    @Test
    void getBlCrossReferenceType_shouldReturnNull_whenBothDocumentDetailsAndPartiesAreNull() {
        Integer blNumber = 1;
        when(mapper.getBLDocumentDetails(blNumber)).thenReturn(null);
        when(mapper.getWebBLTransactionParties(blNumber)).thenReturn(null);

        assertThat(dao.getBlCrossReferenceType(blNumber)).isNull();
    }

    @Test
    void getBlCrossReferenceType_shouldHandleNullEquipmentsAndNullReferences() {
        Integer blNumber = 2;
        BLDocumentDetails documentDetails = new BLDocumentDetails();
        List<WebBLTransactionParty> parties = List.of(new WebBLTransactionParty());

        when(mapper.getBLDocumentDetails(blNumber)).thenReturn(documentDetails);
        when(mapper.getWebBLTransactionParties(blNumber)).thenReturn(parties);
        when(mapper.getBlSailing(blNumber)).thenReturn(new SailingType());
        when(mapper.getLetterOfCredit(blNumber)).thenReturn(new LetterOfCreditType());
        when(mapper.getEquipments(blNumber)).thenReturn(null);
        when(mapper.getWebBLReferences(blNumber)).thenReturn(null);
        when(mapper.getBLComments(blNumber)).thenReturn(null);
        when(mapper.getEmailNotifications(blNumber)).thenReturn(new ArrayList<>());

        BlCrossReferenceType result = dao.getBlCrossReferenceType(blNumber);

        assertThat(result).isNotNull();
        assertThat(result.getEquipment()).isEmpty();
        assertThat(result.getReferences()).isNull();
        assertThat(result.getComments()).isNull();
    }

    @Test
    void getBlCrossReferenceType_shouldHandleCommentWithNullValue() {
        Integer blNumber = 3;
        BLDocumentDetails documentDetails = new BLDocumentDetails();
        List<WebBLTransactionParty> parties = List.of(new WebBLTransactionParty());

        when(mapper.getBLDocumentDetails(blNumber)).thenReturn(documentDetails);
        when(mapper.getWebBLTransactionParties(blNumber)).thenReturn(parties);
        when(mapper.getBlSailing(blNumber)).thenReturn(new SailingType());
        when(mapper.getLetterOfCredit(blNumber)).thenReturn(new LetterOfCreditType());
        when(mapper.getEquipments(blNumber)).thenReturn(List.of(new EquipmentType()));
        when(mapper.getWebBLReferences(blNumber)).thenReturn(List.of(
                Reference.builder().referenceType(ReferenceType.ShipperReferenceNumber).referenceValue("ref1").build()));
        CommentsType commentsType = new CommentsType();
        // commentsType.value is null → comments should NOT be set
        when(mapper.getBLComments(blNumber)).thenReturn(commentsType);
        when(mapper.getEmailNotifications(blNumber)).thenReturn(new ArrayList<>());

        BlCrossReferenceType result = dao.getBlCrossReferenceType(blNumber);

        assertThat(result).isNotNull();
        assertThat(result.getEquipment()).hasSize(1);
        assertThat(result.getReferences()).isNotNull();
        assertThat(result.getComments()).isNull();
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