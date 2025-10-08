package com.inttra.mercury.vas.mappers.hapaglloyd;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.vas.TestUtil;
import com.inttra.mercury.vas.model.hapaglloyd.HapagLloydValueAddedService;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceOffer;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceProduct;
import com.inttra.mercury.vas.model.inttra.constants.RateLevel;
import com.inttra.mercury.vas.model.inttra.constants.RateType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

public class HapaglloydToInttraValuesAddedServiceResponseMapperTest {

    private HapaglloydToInttraValuesAddedServiceResponseMapper hapaglloydToInttraValuesAddedServiceResponseMapper;
    private List<HapagLloydValueAddedService> hlVasResponse;

    @BeforeEach
    public void setUp() throws Exception {
        hapaglloydToInttraValuesAddedServiceResponseMapper = new HapaglloydToInttraValuesAddedServiceResponseMapper();
        hlVasResponse = TestUtil.getJsonResource("HLVasResponse.json", new TypeReference<List<HapagLloydValueAddedService>>() {
        });
    }

    @Test
    public void mapValueAddedServiceProducts() {
        List<ValueAddedServiceProduct> valueAddedServiceProducts = hapaglloydToInttraValuesAddedServiceResponseMapper.mapValueAddedServiceProducts("HLCU", null, "");
    assertNotNull(valueAddedServiceProducts);
    assertEquals(0, valueAddedServiceProducts.size());

        valueAddedServiceProducts = hapaglloydToInttraValuesAddedServiceResponseMapper.mapValueAddedServiceProducts("HLCU", hlVasResponse, "");
    assertNotNull(valueAddedServiceProducts);
    assertEquals(1, valueAddedServiceProducts.size());
    assertEquals(1, valueAddedServiceProducts.get(0).getValueAddedServiceOffers().size());
    }

    @Test
    public void mapValueAddedServiceProduct() {
        ValueAddedServiceProduct valueAddedServiceProduct = hapaglloydToInttraValuesAddedServiceResponseMapper.mapValueAddedServiceProduct("HLCU", hlVasResponse.get(0), "");
    assertNotNull(valueAddedServiceProduct);
    assertEquals("NEW REVENUE PRODUCT TEST", valueAddedServiceProduct.getName());
    assertEquals("HLCU", valueAddedServiceProduct.getScac());
    assertEquals(1, valueAddedServiceProduct.getValueAddedServiceOffers().size());
    }

    @Test
    public void mapValueAddedServiceOffer() {
        ValueAddedServiceOffer valueAddedServiceOffer = hapaglloydToInttraValuesAddedServiceResponseMapper.mapValueAddedServiceOffer(hlVasResponse.get(0));
    assertNotNull(valueAddedServiceOffer);
    assertEquals("REVN1", valueAddedServiceOffer.getChargeCode());
    assertEquals("USD", valueAddedServiceOffer.getCurrencyCode());
    assertEquals("622.0", valueAddedServiceOffer.getRate().toString());
    assertEquals(RateLevel.ContainerUnits, valueAddedServiceOffer.getRateLevel());
    assertEquals(RateType.Amount, valueAddedServiceOffer.getRateType());
    }

    @Test
    public void mapResponse_shouldReturnResponseWithProducts() {
        var mapper = new HapaglloydToInttraValuesAddedServiceResponseMapper();
        var response = mapper.mapResponse("HLCU", hlVasResponse, "en");
        assertNotNull(response);
        assertNotNull(response.getId());
        assertNotNull(response.getValueAddedServiceProducts());
    }

    @Test
    public void getRateLevel_shouldReturnAllBranches() throws Exception {
        var mapper = new HapaglloydToInttraValuesAddedServiceResponseMapper();
        // Use reflection to access private method
        var method = HapaglloydToInttraValuesAddedServiceResponseMapper.class.getDeclaredMethod(
            "getRateLevel",
            com.inttra.mercury.vas.model.hapaglloyd.constants.UnitOfPrice.class,
            com.inttra.mercury.vas.model.hapaglloyd.constants.Scope.class
        );
        method.setAccessible(true);
        var unitOfPriceClass = com.inttra.mercury.vas.model.hapaglloyd.constants.UnitOfPrice.class;
        var scopeClass = com.inttra.mercury.vas.model.hapaglloyd.constants.Scope.class;
        // SHIPMENT/SHIPMENT
        var result1 = method.invoke(mapper, unitOfPriceClass.getEnumConstants()[0], scopeClass.getEnumConstants()[0]);
        assertNotNull(result1);
        // CONTAINER/CONTAINER
        var result2 = method.invoke(mapper, unitOfPriceClass.getEnumConstants()[1], scopeClass.getEnumConstants()[1]);
        assertNotNull(result2);
        // Default branch
        var result3 = method.invoke(mapper, unitOfPriceClass.getEnumConstants()[0], scopeClass.getEnumConstants()[1]);
        assertNotNull(result3);
    }

}
