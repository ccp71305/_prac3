package com.inttra.mercury.vas.client.cma;

import com.inttra.mercury.vas.mappers.cma.InttraToCmaValueAddedServiceRequestMapper;
import com.inttra.mercury.vas.model.cma.Cargo;
import com.inttra.mercury.vas.model.cma.CmaValueAddedServiceRequest;
import com.inttra.mercury.vas.model.cma.constants.Channel;
import com.inttra.mercury.vas.model.cma.constants.HaulageMode;
import com.inttra.mercury.vas.model.cma.constants.Locale;
import com.inttra.mercury.vas.model.cma.constants.MovementType;
import com.inttra.mercury.vas.model.cma.constants.ShippingCompany;
import com.inttra.mercury.vas.model.cma.constants.VolumeUom;
import com.inttra.mercury.vas.model.cma.constants.WeightUom;
import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;

import static com.inttra.mercury.vas.TestUtil.createInttraVasRequest;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class InttraToCmaValueAddedServiceRequestMapperTest {

    @Test
    public void mapValidRequest() {
        InttraToCmaValueAddedServiceRequestMapper mapper = new InttraToCmaValueAddedServiceRequestMapper();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest(ShippingCompany.ANNU.name());
        CmaValueAddedServiceRequest cmaRequest = mapper.mapRequest(inttraValueAddedServiceRequest);
        assertEquals(ShippingCompany.ANNU.getShippingCompanyId(), cmaRequest.getShippingCompany());
        assertEquals(inttraValueAddedServiceRequest.getPlaceOfReceipt(), cmaRequest.getPlaceOfReceipt());
        assertEquals(inttraValueAddedServiceRequest.getPortOfLoad(), cmaRequest.getPortOfLoading());
        assertEquals(inttraValueAddedServiceRequest.getPortOfDischarge(), cmaRequest.getPortOfDischarge());
        assertEquals(inttraValueAddedServiceRequest.getPlaceOfDelivery(), cmaRequest.getPlaceOfDelivery());
        assertEquals(MovementType.Door, cmaRequest.getImportMovementType());
        assertEquals(HaulageMode.Carrier, cmaRequest.getImportHaulageMode());
        assertEquals(MovementType.Door, cmaRequest.getExportMovementType());
        assertEquals(HaulageMode.Carrier, cmaRequest.getExportHaulageMode());
        assertEquals(inttraValueAddedServiceRequest.getDepartureDate() + "T00:00:00Z", cmaRequest.getDepartureDate());
        assertEquals(Locale.fr_FR, cmaRequest.getLocale());
        assertEquals(Channel.BKG, cmaRequest.getChannel());

        Container inttraCargo = inttraValueAddedServiceRequest.getContainers().get(0);
        Cargo cmaCargo = cmaRequest.getCargoes().get(0);
        assertEquals(inttraCargo.getIsoCode(), cmaCargo.getEquipmentSizeType());
        assertEquals(inttraCargo.getQuantity(), cmaCargo.getQuantity());
        assertEquals(inttraCargo.getHsCode(), cmaCargo.getCommodityCode());
        assertEquals(inttraCargo.getTotalNetWeight(), cmaCargo.getTotalNetWeight());
        assertEquals(WeightUom.KG, cmaCargo.getUomWeight());

        assertEquals(inttraCargo.getTotalVolume(), cmaCargo.getVolume());
        assertEquals(VolumeUom.CM, cmaCargo.getUomVolume());
        assertEquals(inttraCargo.isHazardous(), cmaCargo.getHazardous());
        assertEquals(inttraCargo.isOverSized(), cmaCargo.getOversize());
        assertEquals(inttraCargo.isRefrigerated(), cmaCargo.getRefrigerated());
        assertEquals(inttraCargo.isShipperOwned(), cmaCargo.getShipperOwned());
    }

    @Test(expected = WebApplicationException.class)
    public void mapNullRequest() {
        InttraToCmaValueAddedServiceRequestMapper mapper = new InttraToCmaValueAddedServiceRequestMapper();
        mapper.mapRequest(null);
    }

    @Test(expected = WebApplicationException.class)
    public void mapInvalidScac() {
        InttraToCmaValueAddedServiceRequestMapper mapper = new InttraToCmaValueAddedServiceRequestMapper();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("BAD");
        mapper.mapRequest(inttraValueAddedServiceRequest);
    }

    @Test
    public void mapNullMovementType() {
        InttraToCmaValueAddedServiceRequestMapper mapper = new InttraToCmaValueAddedServiceRequestMapper();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest(ShippingCompany.ANNU.name());
        inttraValueAddedServiceRequest.setMovementType(null);
        CmaValueAddedServiceRequest cmaRequest = mapper.mapRequest(inttraValueAddedServiceRequest);
        assertNull(cmaRequest.getImportMovementType());
        assertNull(cmaRequest.getExportMovementType());
    }

    @Test
    public void mapInvalidLocale() {
        InttraToCmaValueAddedServiceRequestMapper mapper = new InttraToCmaValueAddedServiceRequestMapper();
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest(ShippingCompany.ANNU.name());
        inttraValueAddedServiceRequest.setLocale("bad");
        CmaValueAddedServiceRequest cmaRequest = mapper.mapRequest(inttraValueAddedServiceRequest);
        assertEquals(Locale.en_US,cmaRequest.getLocale());
    }
}