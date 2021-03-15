package com.inttra.mercury.vas.mappers.hapaglloyd;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.vas.TestUtil;
import com.inttra.mercury.vas.model.hapaglloyd.HapagLloydValueAddedService;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceOffer;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceProduct;
import com.inttra.mercury.vas.model.inttra.constants.RateLevel;
import com.inttra.mercury.vas.model.inttra.constants.RateType;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class HapaglloydToInttraValuesAddedServiceResponseMapperTest {

    private HapaglloydToInttraValuesAddedServiceResponseMapper hapaglloydToInttraValuesAddedServiceResponseMapper;
    private List<HapagLloydValueAddedService> hlVasResponse;

    @Before
    public void setUp() throws Exception {
        hapaglloydToInttraValuesAddedServiceResponseMapper = new HapaglloydToInttraValuesAddedServiceResponseMapper();
        hlVasResponse = TestUtil.getJsonResource("HLVasResponse.json", new TypeReference<List<HapagLloydValueAddedService>>() {
        });
    }

    @Test
    public void mapValueAddedServiceProducts() {
        List<ValueAddedServiceProduct> valueAddedServiceProducts = hapaglloydToInttraValuesAddedServiceResponseMapper.mapValueAddedServiceProducts("HLCU", null, "");
        Assert.assertNotNull(valueAddedServiceProducts);
        Assert.assertEquals(valueAddedServiceProducts.size(), 0);

        valueAddedServiceProducts = hapaglloydToInttraValuesAddedServiceResponseMapper.mapValueAddedServiceProducts("HLCU", hlVasResponse, "");
        Assert.assertNotNull(valueAddedServiceProducts);
        Assert.assertEquals(valueAddedServiceProducts.size(), 1);
        Assert.assertEquals(valueAddedServiceProducts.get(0).getValueAddedServiceOffers().size(), 1);
    }

    @Test
    public void mapValueAddedServiceProduct() {
        ValueAddedServiceProduct valueAddedServiceProduct = hapaglloydToInttraValuesAddedServiceResponseMapper.mapValueAddedServiceProduct("HLCU", hlVasResponse.get(0), "");
        Assert.assertNotNull(valueAddedServiceProduct);
        Assert.assertEquals(valueAddedServiceProduct.getName(), "NEW REVENUE PRODUCT TEST");
        Assert.assertEquals(valueAddedServiceProduct.getScac(), "HLCU");
        Assert.assertEquals(valueAddedServiceProduct.getValueAddedServiceOffers().size(), 1);
    }

    @Test
    public void mapValueAddedServiceOffer() {
        ValueAddedServiceOffer valueAddedServiceOffer = hapaglloydToInttraValuesAddedServiceResponseMapper.mapValueAddedServiceOffer(hlVasResponse.get(0));
        Assert.assertNotNull(valueAddedServiceOffer);
        Assert.assertEquals(valueAddedServiceOffer.getChargeCode(), "REVN1");
        Assert.assertEquals(valueAddedServiceOffer.getCurrencyCode(), "USD");
        Assert.assertEquals(valueAddedServiceOffer.getAmount().toString(), "622.0");
        Assert.assertEquals(valueAddedServiceOffer.getRateLevel(), RateLevel.ContainerUnits);
        Assert.assertEquals(valueAddedServiceOffer.getRateType(), RateType.Amount);
    }
}
