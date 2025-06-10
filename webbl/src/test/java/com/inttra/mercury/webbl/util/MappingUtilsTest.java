package com.inttra.mercury.webbl.util;

import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.webbl.model.BillOfLading;
import com.inttra.mercury.webbl.model.Date;
import com.inttra.mercury.webbl.model.NetworkParticipant;
import com.inttra.mercury.webbl.model.Reference;
import com.inttra.mercury.webbl.model.WebBLProcessRequest;
import com.inttra.mercury.webbl.model.geography.Geography;
import com.inttra.mercury.webbl.model.schema.BlCrossReferenceType;
import com.inttra.mercury.webbl.model.schema.CarrierBookingNumberType;
import com.inttra.mercury.webbl.model.schema.CarrierNotificationRoutingType;
import com.inttra.mercury.webbl.model.schema.CarrierType;
import com.inttra.mercury.webbl.model.schema.CommentsType;
import com.inttra.mercury.webbl.model.schema.ConsigneeType;
import com.inttra.mercury.webbl.model.schema.ControlType;
import com.inttra.mercury.webbl.model.schema.DocumentType;
import com.inttra.mercury.webbl.model.schema.EquipmentType;
import com.inttra.mercury.webbl.model.schema.ForwarderReferenceNumberType;
import com.inttra.mercury.webbl.model.schema.ForwarderType;
import com.inttra.mercury.webbl.model.schema.INTTRAShippingInstructionIdType;
import com.inttra.mercury.webbl.model.schema.LetterOfCreditType;
import com.inttra.mercury.webbl.model.schema.NotifyType;
import com.inttra.mercury.webbl.model.schema.OtherReferenceNumberType;
import com.inttra.mercury.webbl.model.schema.ReferencesType;
import com.inttra.mercury.webbl.model.schema.RequestorNotificationRoutingType;
import com.inttra.mercury.webbl.model.schema.RequestorType;
import com.inttra.mercury.webbl.model.schema.SailingType;
import com.inttra.mercury.webbl.model.schema.ShipperReferenceNumberType;
import com.inttra.mercury.webbl.model.schema.ShipperType;
import com.inttra.mercury.webbl.model.types.ReferenceType;
import com.inttra.mercury.webbl.networkservices.geography.CacheGeographyService;
import com.inttra.mercury.webbl.networkservices.networkparticipant.AliasCacheKey;
import com.inttra.mercury.webbl.networkservices.networkparticipant.CacheNetworkParticipantService;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class MappingUtilsTest {
    @Test
    void populateSailing_nullSailing_setsTransportNull() {
        BlCrossReferenceType crossRef = mock(BlCrossReferenceType.class);
        when(crossRef.getSailing()).thenReturn(null);
        BillOfLading bl = new BillOfLading();
        CacheGeographyService geo = mock(CacheGeographyService.class);

        MappingUtils.populateSailing(crossRef, bl, geo);

        assertThat(bl.getTransport()).isNull();
    }

    @Test
    void populateSailing_fullSailing_setsTransport() {
        BlCrossReferenceType crossRef = mock(BlCrossReferenceType.class);
        SailingType sailing = mock(SailingType.class);
        when(crossRef.getSailing()).thenReturn(sailing);
        when(sailing.getPortOfLoad()).thenReturn("POL");
        when(sailing.getPortOfDischarge()).thenReturn("POD");
        when(sailing.getPlaceOfReciept()).thenReturn(null);
        when(sailing.getPlaceOfDelivery()).thenReturn(null);
        when(sailing.getIssuingOffice()).thenReturn(null);
        when(sailing.getMainVessel()).thenReturn("VESSEL");
        when(sailing.getMainVoyage()).thenReturn("VOYAGE");
        when(sailing.getMainTransportSailDate()).thenReturn("20240101120000");

        CacheGeographyService geo = mock(CacheGeographyService.class);
        Geography g = mock(Geography.class);
        when(g.getCountryCode()).thenReturn("US");
        when(g.getCountryName()).thenReturn("United States");
        when(g.getSubdivisionName()).thenReturn("NY");
        when(g.getLocationName()).thenReturn("New York");
        when(geo.getByLocationCode(anyString())).thenReturn(Optional.of(g));

        BillOfLading bl = new BillOfLading();
        MappingUtils.populateSailing(crossRef, bl, geo);

        assertThat(bl.getTransport()).isNotNull();
        assertThat(bl.getTransport().getVesselName()).isEqualTo("VESSEL");
        assertThat(bl.getTransport().getConveyanceNumber()).isEqualTo("VOYAGE");
        assertThat(bl.getTransport().getSailDate()).isNotNull();
        assertThat(bl.getTransport().getLocations()).hasSize(2);
    }

    @Test
    void populateLetterOfCredit_null_setsNull() {
        BlCrossReferenceType crossRef = mock(BlCrossReferenceType.class);
        when(crossRef.getLetterOfCredit()).thenReturn(null);
        BillOfLading bl = new BillOfLading();

        MappingUtils.populateLetterOfCredit(crossRef, bl);

        assertThat(bl.getLetterOfCredit()).isNull();
    }

    @Test
    void populateLetterOfCredit_setsFields() {
        BlCrossReferenceType crossRef = mock(BlCrossReferenceType.class);
        LetterOfCreditType lcType = mock(LetterOfCreditType.class);
        when(lcType.getNumber()).thenReturn("LC123");
        when(lcType.getDateOfIssue()).thenReturn("20240101");
        when(crossRef.getLetterOfCredit()).thenReturn(lcType);
        BillOfLading bl = new BillOfLading();

        MappingUtils.populateLetterOfCredit(crossRef, bl);

        assertThat(bl.getLetterOfCredit()).isNotNull();
        assertThat(bl.getLetterOfCredit().getNumber()).isEqualTo("LC123");
    }

    @Test
    void populateEquipments_null_setsNull() {
        BlCrossReferenceType crossRef = mock(BlCrossReferenceType.class);
        when(crossRef.getEquipment()).thenReturn(null);
        BillOfLading bl = new BillOfLading();

        MappingUtils.populateEquipments(crossRef, bl);

        assertThat(bl.getEquipments()).isNull();
    }

    @Test
    void populateEquipments_setsList() {
        BlCrossReferenceType crossRef = mock(BlCrossReferenceType.class);
        EquipmentType eq = mock(EquipmentType.class);
        when(eq.getContainerNumber()).thenReturn("CONT1");
        when(eq.getEquipmentType()).thenReturn("TYPE1");
        when(crossRef.getEquipment()).thenReturn(List.of(eq));
        BillOfLading bl = new BillOfLading();

        MappingUtils.populateEquipments(crossRef, bl);

        assertThat(bl.getEquipments()).hasSize(1);
        assertThat(bl.getEquipments().get(0).getContainerNumber()).isEqualTo("CONT1");
    }

    @Test
    void populateParties_null_setsNull() {
        BlCrossReferenceType crossRef = mock(BlCrossReferenceType.class);
        when(crossRef.getCarrier()).thenReturn(null);
        BillOfLading bl = new BillOfLading();
        CacheNetworkParticipantService np = mock(CacheNetworkParticipantService.class);

        MappingUtils.populateParties(crossRef, bl, np);

        assertThat(bl.getParties()).isNull();
    }

    @Test
    void populateParties_withCarrier_addsParty() {
        BlCrossReferenceType crossRef = mock(BlCrossReferenceType.class);
        CarrierType carrier = mock(CarrierType.class);
        when(carrier.getScac()).thenReturn("SCAC");
        when(crossRef.getCarrier()).thenReturn(carrier);

        NetworkParticipant npObj = mock(NetworkParticipant.class);
        when(npObj.getName()).thenReturn("CarrierName");
        when(npObj.getScacCode()).thenReturn("SCAC");
        when(npObj.getInttraCompanyId()).thenReturn(123);
        when(npObj.getAddress()).thenReturn(Collections.emptyList());

        CacheNetworkParticipantService np = mock(CacheNetworkParticipantService.class);
        when(np.getNetworkParticipantBySCACCode("SCAC")).thenReturn(Optional.of(npObj));

        BillOfLading bl = new BillOfLading();
        MappingUtils.populateParties(crossRef, bl, np);

        assertThat(bl.getParties()).isNotEmpty();
        assertThat(bl.getParties().get(0).getPartyName()).isEqualTo("CarrierName");
    }

    @Test
    void populateReferences_null_setsNull() {
        BlCrossReferenceType crossRef = mock(BlCrossReferenceType.class);
        when(crossRef.getReferences()).thenReturn(null);
        BillOfLading bl = new BillOfLading();

        MappingUtils.populateReferences(crossRef, bl);

        assertThat(bl.getReferences()).isNull();
    }

    @Test
    void populateReferences_setsReferences() {
        BlCrossReferenceType crossRef = mock(BlCrossReferenceType.class);
        ReferencesType refs = mock(ReferencesType.class);
        ForwarderReferenceNumberType frn = mock(ForwarderReferenceNumberType.class);
        when(frn.getFrn()).thenReturn(List.of("FRN1"));
        when(refs.getForwarderReferenceNumber()).thenReturn(frn);
        when(refs.getINTTRAShippingInstructionId()).thenReturn(null);
        when(refs.getShipperReferenceNumber()).thenReturn(null);
        when(refs.getOtherReferenceNumber()).thenReturn(null);
        when(refs.getCarrierBookingNumber()).thenReturn(null);
        when(crossRef.getReferences()).thenReturn(refs);
        BillOfLading bl = new BillOfLading();

        MappingUtils.populateReferences(crossRef, bl);

        assertThat(bl.getReferences()).hasSize(1);
        assertThat(bl.getReferences().get(0).getReferenceValue()).isEqualTo("FRN1");
    }

    @Test
    void populateDocument_null_throwsException() {
        BlCrossReferenceType crossRef = mock(BlCrossReferenceType.class);
        when(crossRef.getDocument()).thenReturn(null);
        BillOfLading bl = new BillOfLading();

        assertThatThrownBy(() -> MappingUtils.populateDocument(crossRef, bl))
                .isInstanceOf(Exception.class)
                .hasMessageContaining("Document is null");
    }

    @Test
    void populateDocument_setsDocument() throws Exception {
        BlCrossReferenceType crossRef = mock(BlCrossReferenceType.class);
        DocumentType docType = mock(DocumentType.class);
        when(docType.getDocumentNumber()).thenReturn("DOC1");
        when(docType.getCreateDateTime()).thenReturn("20240101120000");
        when(docType.getDocumentType()).thenReturn("NEGOTIABLE");
        when(docType.getRatedIndicator()).thenReturn("Y");
        when(docType.getCopyIndicator()).thenReturn("N");
        when(docType.getStockRequired()).thenReturn("N");
        when(crossRef.getDocument()).thenReturn(docType);
        BillOfLading bl = new BillOfLading();

        MappingUtils.populateDocument(crossRef, bl);

        assertThat(bl.getDocument()).isNotNull();
        assertThat(bl.getDocument().getDocumentNumber()).isEqualTo("DOC1");
    }

    @Test
    void populateComments_null_setsNull() {
        BlCrossReferenceType crossRef = mock(BlCrossReferenceType.class);
        when(crossRef.getComments()).thenReturn(null);
        BillOfLading bl = new BillOfLading();

        MappingUtils.populateComments(crossRef, bl);

        assertThat(bl.getComments()).isNull();
    }

    @Test
    void populateComments_setsComments() {
        BlCrossReferenceType crossRef = mock(BlCrossReferenceType.class);
        CommentsType commentsType = mock(CommentsType.class);
        when(commentsType.getComments()).thenReturn("Test comment");
        when(crossRef.getComments()).thenReturn(commentsType);
        BillOfLading bl = new BillOfLading();

        MappingUtils.populateComments(crossRef, bl);

        assertThat(bl.getComments()).containsExactly("Test comment");
    }

    @Test
    void populateControl_null_throwsException() {
        BlCrossReferenceType crossRef = mock(BlCrossReferenceType.class);
        when(crossRef.getControl()).thenReturn(null);
        BillOfLading bl = new BillOfLading();

        assertThatThrownBy(() -> MappingUtils.populateControl(crossRef, bl))
                .isInstanceOf(Exception.class)
                .hasMessageContaining("Control is null");
    }

    @Test
    void populateControl_setsControl() throws Exception {
        BlCrossReferenceType crossRef = mock(BlCrossReferenceType.class);
        ControlType controlType = mock(ControlType.class);
        when(controlType.getSenderId()).thenReturn("SENDER");
        when(controlType.getDocumentSequenceNumber()).thenReturn("SEQ");
        when(controlType.getPdfFileName()).thenReturn("file.pdf");
        when(controlType.getHyperlinkAddress()).thenReturn("http://link");
        when(controlType.getDocumentStatus()).thenReturn("Issued");
        when(crossRef.getControl()).thenReturn(controlType);
        BillOfLading bl = new BillOfLading();

        MappingUtils.populateControl(crossRef, bl);

        assertThat(bl.getControl()).isNotNull();
        assertThat(bl.getControl().getSenderId()).isEqualTo("SENDER");
    }

    @Test
    void transformToWebBLProcessRequests_mapsList() {
        BillOfLading bl = new BillOfLading();
        bl.setBlFeedId("123");
        List<WebBLProcessRequest> result = MappingUtils.transformToWebBLProcessRequests(List.of(bl));
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getWebBLFeedId()).isEqualTo(123);
    }

    @Test
    void populateParties_carrierNoParticipant_addsFallbackCarrier() {
        BlCrossReferenceType crossRef = new BlCrossReferenceType();
        CarrierType carrier = new CarrierType();
        carrier.setScac("SCAC");
        crossRef.setCarrier(carrier);

        CacheNetworkParticipantService np = mock(CacheNetworkParticipantService.class);
        when(np.getNetworkParticipantBySCACCode("SCAC")).thenReturn(Optional.empty());

        BillOfLading bl = new BillOfLading();
        MappingUtils.populateParties(crossRef, bl, np);

        assertThat(bl.getParties()).hasSize(1);
        assertThat(bl.getParties().get(0).getPartyScac()).isEqualTo("SCAC");
    }

    @Test
    void populateParties_carrierWithNotificationRouting() {
        BlCrossReferenceType crossRef = new BlCrossReferenceType();
        CarrierType carrier = new CarrierType();
        carrier.setScac("SCAC");
        CarrierNotificationRoutingType notif = new CarrierNotificationRoutingType();
        notif.setType("APPROVAL");
        notif.setCarrierEmail("mail@carrier.com");
        carrier.setCarrierNotificationRouting(List.of(notif));
        crossRef.setCarrier(carrier);

        NetworkParticipant npObj = new NetworkParticipant();
        npObj.setName("CarrierName");
        //npObj.("SCAC");
        npObj.setInttraCompanyId(123);
        npObj.setAddress(Collections.emptyList());

        CacheNetworkParticipantService np = mock(CacheNetworkParticipantService.class);
        when(np.getNetworkParticipantBySCACCode("SCAC")).thenReturn(Optional.of(npObj));

        BillOfLading bl = new BillOfLading();
        MappingUtils.populateParties(crossRef, bl, np);

        assertThat(bl.getParties().get(0).getContacts()).isNotEmpty();
    }

    @Test
    void populateParties_requestorAllBranches() {
        BlCrossReferenceType crossRef = new BlCrossReferenceType();
        CarrierType carrier = new CarrierType();
        carrier.setScac("SCAC");
        crossRef.setCarrier(carrier);

        RequestorType req = new RequestorType();
        req.setIdType("CARRIER");
        req.setCompanyId("REQID");
        crossRef.setRequestor(req);

        NetworkParticipant carrierNp = new NetworkParticipant();
        carrierNp.setId(1);
        carrierNp.setName("CarrierName");
        //carrierNp.setScacCode("SCAC");
        carrierNp.setInttraCompanyId(123);
        carrierNp.setAddress(Collections.emptyList());

        NetworkParticipant reqNp = new NetworkParticipant();
        reqNp.setName("ReqName");
        reqNp.setInttraCompanyId(456);
        reqNp.setAddress(Collections.emptyList());

        CacheNetworkParticipantService np = mock(CacheNetworkParticipantService.class);
        when(np.getNetworkParticipantBySCACCode("SCAC")).thenReturn(Optional.of(carrierNp));
        when(np.getNetworkParticipantByAlias(any(AliasCacheKey.class))).thenReturn(Optional.of(reqNp));

        BillOfLading bl = new BillOfLading();
        MappingUtils.populateParties(crossRef, bl, np);

        // INTTRA branch
        req.setIdType("INTTRA");
        when(np.getNetworkParticipantByCompanyId("REQID")).thenReturn(Optional.of(reqNp));
        MappingUtils.populateParties(crossRef, bl, np);

        // No participant branch
        req.setIdType("CARRIER");
        when(np.getNetworkParticipantByAlias(any(AliasCacheKey.class))).thenReturn(Optional.empty());
        MappingUtils.populateParties(crossRef, bl, np);

        // With notification routing
        RequestorNotificationRoutingType notif = new RequestorNotificationRoutingType();
        notif.setType("APPROVAL");
        notif.setRequestorEmail("mail@req.com");
        req.setRequestorNotificationRouting(List.of(notif));
        MappingUtils.populateParties(crossRef, bl, np);
    }

    @Test
    void populateParties_shipperAllBranches() {
        BlCrossReferenceType crossRef = new BlCrossReferenceType();
        CarrierType carrier = new CarrierType();
        carrier.setScac("SCAC");
        crossRef.setCarrier(carrier);

        ShipperType shipper = new ShipperType();
        shipper.setIdType("CARRIER");
        shipper.setCompanyId("SHIPID");
        shipper.setShipperName("ShipperName");
        crossRef.setShipper(shipper);

        NetworkParticipant carrierNp = new NetworkParticipant();
        carrierNp.setId(1);
        carrierNp.setName("CarrierName");
        //carrierNp.setScacCode("SCAC");
        carrierNp.setInttraCompanyId(123);
        carrierNp.setAddress(Collections.emptyList());

        NetworkParticipant shipNp = new NetworkParticipant();
        shipNp.setName("ShipName");
        shipNp.setInttraCompanyId(456);
        shipNp.setAddress(Collections.emptyList());

        CacheNetworkParticipantService np = mock(CacheNetworkParticipantService.class);
        when(np.getNetworkParticipantBySCACCode("SCAC")).thenReturn(Optional.of(carrierNp));
        when(np.getNetworkParticipantByAlias(any(AliasCacheKey.class))).thenReturn(Optional.of(shipNp));

        BillOfLading bl = new BillOfLading();
        MappingUtils.populateParties(crossRef, bl, np);

        // INTTRA branch
        shipper.setIdType("INTTRA");
        when(np.getNetworkParticipantByCompanyId("SHIPID")).thenReturn(Optional.of(shipNp));
        MappingUtils.populateParties(crossRef, bl, np);

        // No participant branch
        shipper.setIdType("CARRIER");
        when(np.getNetworkParticipantByAlias(any(AliasCacheKey.class))).thenReturn(Optional.empty());
        MappingUtils.populateParties(crossRef, bl, np);
    }

    @Test
    void populateParties_consigneeAllBranches() {
        BlCrossReferenceType crossRef = new BlCrossReferenceType();
        CarrierType carrier = new CarrierType();
        carrier.setScac("SCAC");
        crossRef.setCarrier(carrier);

        ConsigneeType consignee = new ConsigneeType();
        consignee.setIdType("CARRIER");
        consignee.setCompanyId("CONID");
        consignee.setConsigneeName("ConsName");
        crossRef.setConsignee(consignee);

        NetworkParticipant carrierNp = new NetworkParticipant();
        carrierNp.setId(1);
        carrierNp.setName("CarrierName");
        //carrierNp.setScacCode("SCAC");
        carrierNp.setInttraCompanyId(123);
        carrierNp.setAddress(Collections.emptyList());

        NetworkParticipant conNp = new NetworkParticipant();
        conNp.setName("ConName");
        conNp.setInttraCompanyId(456);
        conNp.setAddress(Collections.emptyList());

        CacheNetworkParticipantService np = mock(CacheNetworkParticipantService.class);
        when(np.getNetworkParticipantBySCACCode("SCAC")).thenReturn(Optional.of(carrierNp));
        when(np.getNetworkParticipantByAlias(any(AliasCacheKey.class))).thenReturn(Optional.of(conNp));

        BillOfLading bl = new BillOfLading();
        MappingUtils.populateParties(crossRef, bl, np);

        // INTTRA branch
        consignee.setIdType("INTTRA");
        when(np.getNetworkParticipantByCompanyId("CONID")).thenReturn(Optional.of(conNp));
        MappingUtils.populateParties(crossRef, bl, np);

        // No participant branch
        consignee.setIdType("CARRIER");
        when(np.getNetworkParticipantByAlias(any(AliasCacheKey.class))).thenReturn(Optional.empty());
        MappingUtils.populateParties(crossRef, bl, np);
    }

    @Test
    void populateParties_forwarderAllBranches() {
        BlCrossReferenceType crossRef = new BlCrossReferenceType();
        CarrierType carrier = new CarrierType();
        carrier.setScac("SCAC");
        crossRef.setCarrier(carrier);

        ForwarderType forwarder = new ForwarderType();
        forwarder.setIdType("CARRIER");
        forwarder.setCompanyId("FWDID");
        forwarder.setForwarderName("FwdName");
        crossRef.setForwarder(forwarder);

        NetworkParticipant carrierNp = new NetworkParticipant();
        carrierNp.setId(1);
        carrierNp.setName("CarrierName");
        //carrierNp.setScacCode("SCAC");
        carrierNp.setInttraCompanyId(123);
        carrierNp.setAddress(Collections.emptyList());

        NetworkParticipant fwdNp = new NetworkParticipant();
        fwdNp.setName("FwdName");
        fwdNp.setInttraCompanyId(456);
        fwdNp.setAddress(Collections.emptyList());

        CacheNetworkParticipantService np = mock(CacheNetworkParticipantService.class);
        when(np.getNetworkParticipantBySCACCode("SCAC")).thenReturn(Optional.of(carrierNp));
        when(np.getNetworkParticipantByAlias(any(AliasCacheKey.class))).thenReturn(Optional.of(fwdNp));

        BillOfLading bl = new BillOfLading();
        MappingUtils.populateParties(crossRef, bl, np);

        // INTTRA branch
        forwarder.setIdType("INTTRA");
        when(np.getNetworkParticipantByCompanyId("FWDID")).thenReturn(Optional.of(fwdNp));
        MappingUtils.populateParties(crossRef, bl, np);

        // No participant branch
        forwarder.setIdType("CARRIER");
        when(np.getNetworkParticipantByAlias(any(AliasCacheKey.class))).thenReturn(Optional.empty());
        MappingUtils.populateParties(crossRef, bl, np);
    }

    @Test
    void populateParties_notifyAllBranches() {
        BlCrossReferenceType crossRef = new BlCrossReferenceType();
        CarrierType carrier = new CarrierType();
        carrier.setScac("SCAC");
        crossRef.setCarrier(carrier);

        NotifyType notify = new NotifyType();
        notify.setIdType("CARRIER");
        notify.setCompanyId("NOTID");
        notify.setNotifyName("NotifyName");
        crossRef.setNotify(notify);

        NetworkParticipant carrierNp = new NetworkParticipant();
        carrierNp.setId(1);
        carrierNp.setName("CarrierName");
        //carrierNp.setScacCode("SCAC");
        carrierNp.setInttraCompanyId(123);
        carrierNp.setAddress(Collections.emptyList());

        NetworkParticipant notNp = new NetworkParticipant();
        notNp.setName("NotName");
        notNp.setInttraCompanyId(456);
        notNp.setAddress(Collections.emptyList());

        CacheNetworkParticipantService np = mock(CacheNetworkParticipantService.class);
        when(np.getNetworkParticipantBySCACCode("SCAC")).thenReturn(Optional.of(carrierNp));
        when(np.getNetworkParticipantByAlias(any(AliasCacheKey.class))).thenReturn(Optional.of(notNp));

        BillOfLading bl = new BillOfLading();
        MappingUtils.populateParties(crossRef, bl, np);

        // INTTRA branch
        notify.setIdType("INTTRA");
        when(np.getNetworkParticipantByCompanyId("NOTID")).thenReturn(Optional.of(notNp));
        MappingUtils.populateParties(crossRef, bl, np);

        // No participant branch
        notify.setIdType("CARRIER");
        when(np.getNetworkParticipantByAlias(any(AliasCacheKey.class))).thenReturn(Optional.empty());
        MappingUtils.populateParties(crossRef, bl, np);
    }

    @Test
    void getAddress_variousFields() {
        NetworkParticipant np = new NetworkParticipant();
        Address addr = new Address();
        addr.setStreet1("S1");
        addr.setStreet2("S2");
        addr.setCity("C");
        addr.setState("ST");
        addr.setCountry("CO");
        addr.setZip("ZP");
        np.setAddress(List.of(addr));
        String result = invokeGetAddress(np);
        assertThat(result).contains("S1").contains("C").contains("ST").contains("CO").contains("ZP");
    }

    @Test
    void getAddress_nullAndEmpty() {
        assertThat(invokeGetAddress(null)).isEmpty();
        NetworkParticipant np = new NetworkParticipant();
        np.setAddress(null);
        assertThat(invokeGetAddress(np)).isEmpty();
    }

    private String invokeGetAddress(NetworkParticipant np) {
        try {
            var m = MappingUtils.class.getDeclaredMethod("getAddress", NetworkParticipant.class);
            m.setAccessible(true);
            return (String) m.invoke(null, np);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void populateReferences_allTypes() {
        BlCrossReferenceType crossRef = new BlCrossReferenceType();
        ReferencesType refs = new ReferencesType();

        ForwarderReferenceNumberType frn = new ForwarderReferenceNumberType();
        frn.setFrn(List.of("FRN1"));
        refs.setForwarderReferenceNumber(frn);

        INTTRAShippingInstructionIdType si = new INTTRAShippingInstructionIdType();
        si.setSiId(List.of("SI1"));
        refs.setINTTRAShippingInstructionId(si);

        ShipperReferenceNumberType srn = new ShipperReferenceNumberType();
        srn.setSrn(List.of("SRN1"));
        refs.setShipperReferenceNumber(srn);

        OtherReferenceNumberType orn = new OtherReferenceNumberType();
        orn.setOrn(List.of("ORN1"));
        refs.setOtherReferenceNumber(orn);

        CarrierBookingNumberType cbn = new CarrierBookingNumberType();
        cbn.setCbn(List.of("CBN1"));
        refs.setCarrierBookingNumber(cbn);

        crossRef.setReferences(refs);
        BillOfLading bl = new BillOfLading();

        MappingUtils.populateReferences(crossRef, bl);

        assertThat(bl.getReferences()).hasSize(5);
        assertThat(bl.getReferences().stream().map(Reference::getReferenceType)).contains(
                ReferenceType.FreightForwarderRefNumber,
                ReferenceType.INTTRASINumber,
                ReferenceType.ShipperReferenceNumber,
                ReferenceType.OtherReferenceNumber,
                ReferenceType.BookingNumber
        );
    }

    @Test
    void populateComments_emptyString() {
        BlCrossReferenceType crossRef = new BlCrossReferenceType();
        CommentsType commentsType = new CommentsType();
        commentsType.setComments("");
        crossRef.setComments(commentsType);
        BillOfLading bl = new BillOfLading();
        MappingUtils.populateComments(crossRef, bl);
        assertThat(bl.getComments()).containsExactly("");
    }

    @Test
    void getDate_allBranches() {
        // 14 chars
        var d1 = invokeGetDate("20240101120000");
        assertThat(d1).isNotNull();
        // 8 chars
        var d2 = invokeGetDate("20240101");
        assertThat(d2).isNotNull();
        // null
        assertThat(invokeGetDate(null)).isNull();
        // invalid
        assertThat(invokeGetDate("123")).isNull();
    }

    private Date invokeGetDate(String s) {
        try {
            var m = MappingUtils.class.getDeclaredMethod("getDate", String.class);
            m.setAccessible(true);
            return (Date) m.invoke(null, s);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}