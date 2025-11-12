package com.inttra.mercury.vas.mappers.cma;

import static com.inttra.mercury.vas.TestUtil.createContainerType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.vas.client.cma.CmaAssetClient;
import com.inttra.mercury.vas.config.ExternalServiceDefinition;
import com.inttra.mercury.vas.model.cma.CargoPricedVas;
import com.inttra.mercury.vas.model.cma.CmaValueAddedServiceResponse;
import com.inttra.mercury.vas.model.cma.PricedVas;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceOffer;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceProduct;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import com.inttra.mercury.vas.model.inttra.constants.RateLevel;
import com.inttra.mercury.vas.model.inttra.constants.RateType;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import com.inttra.mercury.vas.networkservices.container.model.ContainerType;

public class CmaToInttraValuesAddedServiceResponseMapperTest {
    private final static String CMA_RESPONSE = "{\n" +
            " \"cargoPricedVas\": [\n" +
            "  {\n" +
            "   \"chargeCode\": \"CVS01\",\n" +
            "   \"variantName\": \"Guarantee up to USD 25 000 per container\",\n" +
            "   \"variantDescription\": \"To secure your cargo value up to USD 25 000 per container\",\n" +
            "   \"productName\": \"Cargo Value Serenity\",\n" +
            "   \"productDescription\": \"Cargo Value Serenity is extending Bill of Lading conditions, allowing you to benefit from full compensation in the event of loss or damage to your cargo, subject to Serenity’s Terms and Conditions.\\n\\nIts purpose is to increase the limits of compensation established by International Conventions.\\n\\nWith Cargo Value SERENITY, you can forget about formalities, endless legal disputes with carriers and unpleasant discussions with the bank. With your cargo guaranteed door-to-door, managing your supply chain is smoother, safer and more cost-effective. Take advantage from a worldwide support with the people who know your shipment best constantly by your side.\",\n" +
            "   \"productShortDescription\": \"Focus on your business, we take care of your cargo\",\n" +
            "   \"productMainImage\": null,\n" +
            "   \"productFlyer\": \"https://www.cma-cgm.com/static/ecommerce/VASAssets/en_US/SERENITY%20cargo%20value%20guarantee%20-%20Flyer%20English.pdf\",\n" +
            "   \"bestSeller\": false,\n" +
            "   \"contactEmail\": null,\n" +
            "   \"featured\": true,\n" +
            "   \"termsAndConditions\": \"https://www.cma-cgm.com/static/eCommerce/VASAssets/en_US/Cargo%20value%20serenity%20-%20TC%20English%20-%20April%202023.pdf\",\n" +
            "   \"termsAndConditionsValidationRequired\": true,\n" +
            "   \"subscribable\": true,\n" +
            "   \"subscriptionMode\": \"cargoline\",\n" +
            "   \"family\": \"insurance_serenity\",\n" +
            "   \"calculationMethod\": \"UNI\",\n" +
            "   \"quantity\": 1,\n" +
            "   \"currencyCode\": \"USD\",\n" +
            "   \"rate\": 49,\n" +
            "   \"amount\": 49,\n" +
            "   \"taxCode\": null,\n" +
            "   \"taxRate\": null,\n" +
            "   \"taxName\": null,\n" +
            "   \"currencyName\": \"US Dollar\",\n" +
            "   \"equipmentIsoCode\": \"40ST\"\n" +
            "  }\n" +
            " ],\n" +
            " \"blPricedVas\": [\n" +
            "  {\n" +
            "   \"chargeCode\": \"CVS00\",\n" +
            "   \"variantName\": \"Guarantee up to USD 25 000 per container\",\n" +
            "   \"variantDescription\": \"To secure your cargo value up to USD 25 000 per container\",\n" +
            "   \"productName\": \"Cargo Value Serenity\",\n" +
            "   \"productDescription\": \"Cargo Value Serenity is extending Bill of Lading conditions, allowing you to benefit from full compensation in the event of loss or damage to your cargo, subject to Serenity’s Terms and Conditions.\\n\\nIts purpose is to increase the limits of compensation established by International Conventions.\\n\\nWith Cargo Value SERENITY, you can forget about formalities, endless legal disputes with carriers and unpleasant discussions with the bank. With your cargo guaranteed door-to-door, managing your supply chain is smoother, safer and more cost-effective. Take advantage from a worldwide support with the people who know your shipment best constantly by your side.\",\n" +
            "   \"productShortDescription\": \"Focus on your business, we take care of your cargo\",\n" +
            "   \"productMainImage\": null,\n" +
            "   \"productFlyer\": \"https://www.cma-cgm.com/static/ecommerce/VASAssets/en_US/SERENITY%20cargo%20value%20guarantee%20-%20Flyer%20English.pdf\",\n" +
            "   \"bestSeller\": false,\n" +
            "   \"contactEmail\": null,\n" +
            "   \"featured\": true,\n" +
            "   \"termsAndConditions\": \"https://www.cma-cgm.com/static/eCommerce/VASAssets/en_US/Cargo%20value%20serenity%20-%20TC%20English%20-%20April%202023.pdf\",\n" +
            "   \"termsAndConditionsValidationRequired\": true,\n" +
            "   \"subscribable\": true,\n" +
            "   \"subscriptionMode\": \"shipmentlevel\",\n" +
            "   \"family\": \"insurance_serenity\",\n" +
            "   \"calculationMethod\": \"PRC\",\n" +
            "   \"quantity\": 0,\n" +
            "   \"currencyCode\": \"USD\",\n" +
            "   \"rate\": 0.2,\n" +
            "   \"amount\": 10,\n" +
            "   \"taxCode\": null,\n" +
            "   \"taxRate\": null,\n" +
            "   \"taxName\": null,\n" +
            "   \"currencyName\": \"US Dollar\"\n" +
            "  }\n" +
            " ]\n" +
            "}";

    private final static String CMA_RESPONSE_WITH_TWO_PRODUCTS = "{\n" +
            " \"cargoPricedVas\": [\n" +
            "  {\n" +
            "   \"chargeCode\": \"CVS01\",\n" +
            "   \"variantName\": \"Guarantee up to USD 25 000 per container\",\n" +
            "   \"variantDescription\": \"To secure your cargo value up to USD 25 000 per container\",\n" +
            "   \"productName\": \"Cargo Value Serenity\",\n" +
            "   \"productDescription\": \"Cargo Value Serenity is extending Bill of Lading conditions, allowing you to benefit from full compensation in the event of loss or damage to your cargo, subject to Serenity’s Terms and Conditions.\\n\\nIts purpose is to increase the limits of compensation established by International Conventions.\\n\\nWith Cargo Value SERENITY, you can forget about formalities, endless legal disputes with carriers and unpleasant discussions with the bank. With your cargo guaranteed door-to-door, managing your supply chain is smoother, safer and more cost-effective. Take advantage from a worldwide support with the people who know your shipment best constantly by your side.\",\n" +
            "   \"productShortDescription\": \"Focus on your business, we take care of your cargo\",\n" +
            "   \"productMainImage\": null,\n" +
            "   \"productFlyer\": null,\n" +
            "   \"bestSeller\": false,\n" +
            "   \"contactEmail\": null,\n" +
            "   \"featured\": true,\n" +
            "   \"termsAndConditions\": \"https://www.cma-cgm.com/static/eCommerce/VASAssets/en_US/Cargo%20value%20serenity%20-%20TC%20English%20-%20April%202023.pdf\",\n" +
            "   \"termsAndConditionsValidationRequired\": true,\n" +
            "   \"subscribable\": true,\n" +
            "   \"subscriptionMode\": \"cargoline\",\n" +
            "   \"family\": \"insurance_serenity\",\n" +
            "   \"calculationMethod\": \"UNI\",\n" +
            "   \"quantity\": 1,\n" +
            "   \"currencyCode\": \"USD\",\n" +
            "   \"rate\": 49,\n" +
            "   \"amount\": 49,\n" +
            "   \"taxCode\": null,\n" +
            "   \"taxRate\": null,\n" +
            "   \"taxName\": null,\n" +
            "   \"currencyName\": \"US Dollar\",\n" +
            "   \"equipmentIsoCode\": \"40ST\"\n" +
            "  }\n" +
            " ],\n" +
            " \"blPricedVas\": [\n" +
            "  {\n" +
            "   \"chargeCode\": \"CVS00\",\n" +
            "   \"variantName\": \"Guarantee up to USD 25 000 per container\",\n" +
            "   \"variantDescription\": \"To secure your cargo value up to USD 25 000 per container\",\n" +
            "   \"productName\": \"Some Other Service\",\n" +
            "   \"productDescription\": \"Some Other Service is extending Bill of Lading conditions, allowing you to benefit from full compensation in the event of loss or damage to your cargo, subject to Serenity’s Terms and Conditions.\\n\\nIts purpose is to increase the limits of compensation established by International Conventions.\\n\\nWith Cargo Value SERENITY, you can forget about formalities, endless legal disputes with carriers and unpleasant discussions with the bank. With your cargo guaranteed door-to-door, managing your supply chain is smoother, safer and more cost-effective. Take advantage from a worldwide support with the people who know your shipment best constantly by your side.\",\n" +
            "   \"productShortDescription\": \"Focus on your business, we take care of your cargo\",\n" +
            "   \"productMainImage\": null,\n" +
            "   \"productFlyer\": null,\n" +
            "   \"bestSeller\": false,\n" +
            "   \"contactEmail\": null,\n" +
            "   \"featured\": true,\n" +
            "   \"termsAndConditions\": \"https://www.cma-cgm.com/static/eCommerce/VASAssets/en_US/Cargo%20value%20serenity%20-%20TC%20English%20-%20April%202023.pdf\",\n" +
            "   \"termsAndConditionsValidationRequired\": true,\n" +
            "   \"subscribable\": true,\n" +
            "   \"subscriptionMode\": \"shipmentlevel\",\n" +
            "   \"family\": \"insurance_serenity\",\n" +
            "   \"calculationMethod\": \"PRC\",\n" +
            "   \"quantity\": 0,\n" +
            "   \"currencyCode\": \"USD\",\n" +
            "   \"rate\": 0.2,\n" +
            "   \"amount\": 10,\n" +
            "   \"taxCode\": null,\n" +
            "   \"taxRate\": null,\n" +
            "   \"taxName\": null,\n" +
            "   \"currencyName\": \"US Dollar\"\n" +
            "  }\n" +
            " ]\n" +
            "}";

    private final static String CMA_SORT_RESPONSE = "{\n" +
            " \"cargoPricedVas\": [\n" +
            "  {\n" +
            "   \"chargeCode\": \"CTR36\",\n" +
            "   \"variantName\": \"Humidity Control\",\n" +
            "   \"productName\": \"Humidity Control\",\n" +
            "   \"bestSeller\": false,\n" +
            "   \"featured\": false,\n" +
            "   \"subscribable\": true,\n" +
            "   \"subscriptionMode\": \"cargoline\",\n" +
            "   \"calculationMethod\": \"UNI\",\n" +
            "   \"quantity\": 1,\n" +
            "   \"rate\": 150,\n" +
            "   \"equipmentIsoCode\": \"40ST\"\n" +
            "  },\n" +
            "  {\n" +
            "   \"chargeCode\": \"XXXX\",\n" +
            "   \"variantName\": \"Excluded Variance\",\n" +
            "   \"productName\": \"Excluded Variance\",\n" +
            "   \"bestSeller\": false,\n" +
            "   \"featured\": false,\n" +
            "   \"subscribable\": false,\n" +
            "   \"subscriptionMode\": \"cargoline\",\n" +
            "   \"calculationMethod\": \"UNI\",\n" +
            "   \"quantity\": 1,\n" +
            "   \"rate\": 125,\n" +
            "   \"equipmentIsoCode\": \"40ST\"\n" +
            "  },\n" +
            "  {\n" +
            "   \"chargeCode\": \"CVS01\",\n" +
            "   \"variantName\": \"Guarantee up to USD 25 000 per container\",\n" +
            "   \"productName\": \"Cargo Value Serenity\",\n" +
            "   \"bestSeller\": false,\n" +
            "   \"featured\": true,\n" +
            "   \"subscribable\": true,\n" +
            "   \"subscriptionMode\": \"cargoline\",\n" +
            "   \"calculationMethod\": \"UNI\",\n" +
            "   \"quantity\": 1,\n" +
            "   \"rate\": 49,\n" +
            "   \"equipmentIsoCode\": \"40ST\"\n" +
            "  },\n" +
            "  {\n" +
            "   \"chargeCode\": \"CVS02\",\n" +
            "   \"variantName\": \"Guarantee up to USD 50 000 per container\",\n" +
            "   \"productName\": \"Cargo Value Serenity\",\n" +
            "   \"bestSeller\": false,\n" +
            "   \"featured\": true,\n" +
            "   \"subscribable\": true,\n" +
            "   \"subscriptionMode\": \"cargoline\",\n" +
            "   \"calculationMethod\": \"UNI\",\n" +
            "   \"quantity\": 1,\n" +
            "   \"rate\": 98,\n" +
            "   \"equipmentIsoCode\": \"40ST\"\n" +
            "  },\n" +
            "  {\n" +
            "   \"chargeCode\": \"DTC01\",\n" +
            "   \"variantName\": \"Container Serenity\",\n" +
            "   \"productName\": \"Container Serenity\",\n" +
            "   \"bestSeller\": true,\n" +
            "   \"featured\": false,\n" +
            "   \"subscribable\": true,\n" +
            "   \"subscriptionMode\": \"cargoline\",\n" +
            "   \"calculationMethod\": \"UNI\",\n" +
            "   \"quantity\": 1,\n" +
            "   \"rate\": 25,\n" +
            "   \"equipmentIsoCode\": \"40ST\"\n" +
            "  },\n" +
            "  {\n" +
            "   \"chargeCode\": \"SEA07\",\n" +
            "   \"variantName\": \"Bar Locks\",\n" +
            "   \"productName\": \"Bar Locks\",\n" +
            "   \"bestSeller\": true,\n" +
            "   \"featured\": false,\n" +
            "   \"subscribable\": true,\n" +
            "   \"subscriptionMode\": \"unitspercargoline\",\n" +
            "   \"calculationMethod\": \"FIX\",\n" +
            "   \"quantity\": 1,\n" +
            "   \"rate\": 300,\n" +
            "   \"equipmentIsoCode\": \"40ST\"\n" +
            "  },\n" +
            "  {\n" +
            "   \"chargeCode\": \"GUA05\",\n" +
            "   \"variantName\": \"SeaPriority\",\n" +
            "   \"productName\": \"SeaPriority\",\n" +
            "   \"bestSeller\": false,\n" +
            "   \"featured\": true,\n" +
            "   \"subscribable\": true,\n" +
            "   \"subscriptionMode\": \"cargoline\",\n" +
            "   \"calculationMethod\": \"UNI\",\n" +
            "   \"quantity\": 1,\n" +
            "   \"rate\": 150,\n" +
            "   \"equipmentIsoCode\": \"40ST\"\n" +
            "  },\n" +
            "  {\n" +
            "   \"chargeCode\": \"CAR84\",\n" +
            "   \"variantName\": \"Rapid rail\",\n" +
            "   \"productName\": \"Rapid rail\",\n" +
            "   \"bestSeller\": true,\n" +
            "   \"featured\": false,\n" +
            "   \"subscribable\": true,\n" +
            "   \"subscriptionMode\": \"shipmentlevel\",\n" +
            "   \"calculationMethod\": \"UNI\",\n" +
            "   \"quantity\": 1,\n" +
            "   \"rate\": 500,\n" +
            "   \"equipmentIsoCode\": \"40ST\"\n" +
            "  }\n" +
            " ],\n" +
            " \"blPricedVas\": [\n" +
            "  {\n" +
            "   \"chargeCode\": \"CUS18\",\n" +
            "   \"variantName\": \"Customs Clearance Destination\",\n" +
            "   \"productName\": \"Customs Clearance Destination\",\n" +
            "   \"bestSeller\": true,\n" +
            "   \"featured\": false,\n" +
            "   \"subscribable\": true,\n" +
            "   \"subscriptionMode\": \"shipmentlevel\",\n" +
            "   \"calculationMethod\": \"FIX\",\n" +
            "   \"quantity\": 1,\n" +
            "   \"rate\": 75,\n" +
            "   \"currencyName\": \"US Dollar\"\n" +
            "  },\n" +
            "  {\n" +
            "   \"chargeCode\": \"CVS00\",\n" +
            "   \"variantName\": \"It's a special cargo and you need another level of coverage? Get a tailor-made offer\",\n" +
            "   \"productName\": \"Cargo Value Serenity\",\n" +
            "   \"bestSeller\": false,\n" +
            "   \"featured\": true,\n" +
            "   \"subscribable\": true,\n" +
            "   \"subscriptionMode\": \"shipmentlevel\",\n" +
            "   \"calculationMethod\": \"PRC\",\n" +
            "   \"quantity\": 0,\n" +
            "   \"rate\": 0.2,\n" +
            "   \"currencyName\": \"US Dollar\"\n" +
            "  },\n" +
            "  {\n" +
            "   \"chargeCode\": \"NET01\",\n" +
            "   \"variantName\": \"Link up\",\n" +
            "   \"productName\": \"Link up\",\n" +
            "   \"bestSeller\": false,\n" +
            "   \"featured\": false,\n" +
            "   \"subscribable\": true,\n" +
            "   \"subscriptionMode\": \"shipmentlevel\",\n" +
            "   \"calculationMethod\": \"FIX\",\n" +
            "   \"quantity\": 1,\n" +
            "   \"rate\": 1234,\n" +
            "   \"currencyName\": \"US Dollar\"\n" +
            "  },\n" +
            "  {\n" +
            "   \"chargeCode\": \"GUA99\",\n" +
            "   \"variantName\": \"Super Rapid discharge\",\n" +
            "   \"productName\": \"Rapid discharge\",\n" +
            "   \"bestSeller\": true,\n" +
            "   \"featured\": true,\n" +
            "   \"subscribable\": true,\n" +
            "   \"subscriptionMode\": \"shipmentlevel\",\n" +
            "   \"calculationMethod\": \"FIX\",\n" +
            "   \"quantity\": 1,\n" +
            "   \"rate\": 1725,\n" +
            "   \"currencyName\": \"US Dollar\"\n" +
            "  },\n" +
            "  {\n" +
            "   \"chargeCode\": \"GUA09\",\n" +
            "   \"variantName\": \"Rapid discharge\",\n" +
            "   \"productName\": \"Rapid discharge\",\n" +
            "   \"bestSeller\": true,\n" +
            "   \"featured\": true,\n" +
            "   \"subscribable\": true,\n" +
            "   \"subscriptionMode\": \"shipmentlevel\",\n" +
            "   \"calculationMethod\": \"FIX\",\n" +
            "   \"quantity\": 1,\n" +
            "   \"rate\": 425,\n" +
            "   \"currencyName\": \"US Dollar\"\n" +
            "  }\n" +
            " ]\n" +
            "}";

    private final static ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private final static String URL = "url";
    private final static String LOCALE = "locale";

    @Mock
    ContainerTypeClient containerTypeClient;

    CmaAssetClient cmaAssetClient;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        ExternalServiceDefinition cmaAssetDef = new ExternalServiceDefinition();
        cmaAssetDef.setUri(URL);
        cmaAssetClient = new CmaAssetClient(cmaAssetDef);
    }

    @Test
    public void mapResponseValid() throws IOException {
        CmaValueAddedServiceResponse cmaResponse = OBJECT_MAPPER.readValue(CMA_RESPONSE, CmaValueAddedServiceResponse.class);
        String containerCode = cmaResponse.getCargoPricedVasList().get(0).getEquipmentSizeType();
        ContainerType containerType = createContainerType(containerCode);
        Mockito.when(
            containerTypeClient.getContainerType(Mockito.anyString())).thenReturn(containerType);
        PricedVas cmaBlPricedVas = cmaResponse.getBlPricedVasList().get(0);
        CargoPricedVas cmatContainerPricedVas = cmaResponse.getCargoPricedVasList().get(0);
        CmaToInttraValuesAddedServiceResponseMapper cmaToInttraMapper = new CmaToInttraValuesAddedServiceResponseMapper(containerTypeClient, cmaAssetClient);
        ValueAddedServiceResponse inttraResponse = cmaToInttraMapper.mapResponse("scac", LOCALE, cmaResponse);

        assertEquals(1, inttraResponse.getValueAddedServiceProducts().size());
        ValueAddedServiceProduct inttraProduct = inttraResponse.getValueAddedServiceProducts().get(0);
        assertNotNull(inttraProduct);

        assertEquals("scac", inttraProduct.getScac());
        assertEquals(cmaBlPricedVas.getFamily(), inttraProduct.getFamily());
        assertEquals(cmaBlPricedVas.getProductName(), inttraProduct.getName());
        assertEquals(cmaBlPricedVas.getProductDescription(), inttraProduct.getDescription());
        assertEquals(cmaBlPricedVas.getProductShortDescription(), inttraProduct.getShortDescription());
        assertEquals(encode(cmaBlPricedVas.getProductMainImageUrl()), inttraProduct.getMainImageUrl());
        assertEquals(cmaBlPricedVas.getProductFlyerUrl(), inttraProduct.getFlyerUrl());
        assertEquals(cmaBlPricedVas.isBestSeller(), inttraProduct.isBestSeller());
        assertEquals(cmaBlPricedVas.getContactEmail(), inttraProduct.getContactEmail());
        assertEquals(cmaBlPricedVas.isFeatured(), inttraProduct.isFeatured());
        assertEquals(2, inttraResponse.getValueAddedServiceProducts().get(0).getValueAddedServiceOffers().size());

        ValueAddedServiceOffer inttraPricedOffer = inttraProduct.getValueAddedServiceOffers()
                .stream()
                .filter(offer -> offer.getChargeCode().equalsIgnoreCase("CVS00"))
                .findFirst()
                .orElse(null);

        assertNotNull(inttraPricedOffer);
        assertEquals(cmaBlPricedVas.getQuantity(), inttraPricedOffer.getQuantity());
        assertEquals(cmaBlPricedVas.getCurrencyCode(), inttraPricedOffer.getCurrencyCode());
        assertEquals(cmaBlPricedVas.getRate(), inttraPricedOffer.getRate());
        assertEquals(RateType.Percentage, inttraPricedOffer.getRateType());
        assertEquals(cmaBlPricedVas.getAmount(), inttraPricedOffer.getAmount());
        assertEquals(cmaBlPricedVas.getTaxCode(), inttraPricedOffer.getTaxCode());
        assertEquals(cmaBlPricedVas.getTaxRate(), inttraPricedOffer.getTaxRate());
        assertEquals(cmaBlPricedVas.getTaxName(), inttraPricedOffer.getTaxName());
        assertEquals(cmaBlPricedVas.getCurrencyName(), inttraPricedOffer.getCurrencyName());
        assertEquals(cmaBlPricedVas.getChargeCode(), inttraPricedOffer.getChargeCode());
        assertEquals(cmaBlPricedVas.isSubscribable(), inttraPricedOffer.isSubscribable());
        assertEquals(RateLevel.Shipment, inttraPricedOffer.getRateLevel());
        assertEquals(cmaBlPricedVas.getVariantName(), inttraPricedOffer.getVariantName());
        assertEquals(cmaBlPricedVas.getVariantDescription(), inttraPricedOffer.getVariantDescription());
        assertEquals(cmaBlPricedVas.getTermsAndConditionsUrl(), inttraPricedOffer.getTermsAndConditionsUrl());
        assertEquals(cmaBlPricedVas.isTermsAndConditionsValidationRequired(), inttraPricedOffer.isTermsAndConditionsValidationRequired());

        ValueAddedServiceOffer inttraContainerPricedOffer = inttraProduct.getValueAddedServiceOffers()
                .stream()
                .filter(offer -> offer.getChargeCode().equalsIgnoreCase("CVS01"))
                .findFirst()
                .orElse(null);
        assertNotNull(inttraContainerPricedOffer);
        assertEquals(cmatContainerPricedVas.getEquipmentIsoCode(), inttraContainerPricedOffer.getContainerIsoCode());
        assertEquals(cmatContainerPricedVas.getQuantity(), inttraContainerPricedOffer.getQuantity());
        assertEquals(cmatContainerPricedVas.getCurrencyCode(), inttraContainerPricedOffer.getCurrencyCode());
        assertEquals(cmatContainerPricedVas.getRate(), inttraContainerPricedOffer.getRate());
        assertEquals(RateType.Amount, inttraContainerPricedOffer.getRateType());
        assertEquals(cmatContainerPricedVas.getAmount(), inttraContainerPricedOffer.getAmount());
        assertEquals(cmatContainerPricedVas.getTaxCode(), inttraContainerPricedOffer.getTaxCode());
        assertEquals(cmatContainerPricedVas.getTaxRate(), inttraContainerPricedOffer.getTaxRate());
        assertEquals(cmatContainerPricedVas.getTaxName(), inttraContainerPricedOffer.getTaxName());
        assertEquals(cmatContainerPricedVas.getCurrencyName(), inttraContainerPricedOffer.getCurrencyName());
        assertEquals(cmatContainerPricedVas.getChargeCode(), inttraContainerPricedOffer.getChargeCode());
        assertEquals(cmatContainerPricedVas.isSubscribable(), inttraContainerPricedOffer.isSubscribable());
        assertEquals(RateLevel.ContainerLine, inttraContainerPricedOffer.getRateLevel());
        assertEquals(cmatContainerPricedVas.getVariantName(), inttraContainerPricedOffer.getVariantName());
        assertEquals(cmatContainerPricedVas.getVariantDescription(), inttraContainerPricedOffer.getVariantDescription());
        assertEquals(cmatContainerPricedVas.getTermsAndConditionsUrl(), inttraContainerPricedOffer.getTermsAndConditionsUrl());
        assertEquals(cmatContainerPricedVas.isTermsAndConditionsValidationRequired(), inttraContainerPricedOffer.isTermsAndConditionsValidationRequired());
    }

    @Test
    public void mapResponseInvalidContainerType() throws IOException {
        CmaValueAddedServiceResponse cmaResponse = OBJECT_MAPPER.readValue(CMA_RESPONSE, CmaValueAddedServiceResponse.class);
        String containerCode = cmaResponse.getCargoPricedVasList().get(0).getEquipmentSizeType();
      Mockito.when(
            containerTypeClient.getContainerType(Mockito.anyString())).thenReturn(null);
        CmaToInttraValuesAddedServiceResponseMapper cmaToInttraMapper = new CmaToInttraValuesAddedServiceResponseMapper(containerTypeClient, cmaAssetClient);
        ValueAddedServiceResponse inttraResponse = cmaToInttraMapper.mapResponse("scac", "locale", cmaResponse);
        ValueAddedServiceProduct inttraProduct = inttraResponse.getValueAddedServiceProducts().get(0);

        ValueAddedServiceOffer inttraPricedOffer = inttraProduct.getValueAddedServiceOffers()
                .stream()
                .filter(offer -> offer.getChargeCode().equalsIgnoreCase("CVS00"))
                .findFirst()
                .orElse(null);

        assertNotNull(inttraPricedOffer);

        ValueAddedServiceOffer inttraContainerPricedOffer = inttraProduct.getValueAddedServiceOffers()
                .stream()
                .filter(offer -> offer.getChargeCode().equalsIgnoreCase("CVS01"))
                .findFirst()
                .orElse(null);
        assertNull(inttraContainerPricedOffer);
    }

    @Test
    public void mapResponseTwoProducts() throws IOException {
        CmaValueAddedServiceResponse cmaResponse = OBJECT_MAPPER.readValue(CMA_RESPONSE_WITH_TWO_PRODUCTS, CmaValueAddedServiceResponse.class);
        String containerCode = cmaResponse.getCargoPricedVasList().get(0).getEquipmentSizeType();
        ContainerType containerType = createContainerType(containerCode);
    Mockito.when(
            containerTypeClient.getContainerType(Mockito.anyString())).thenReturn(containerType);
        CmaToInttraValuesAddedServiceResponseMapper cmaToInttraMapper = new CmaToInttraValuesAddedServiceResponseMapper(containerTypeClient, cmaAssetClient);
        ValueAddedServiceResponse inttraResponse = cmaToInttraMapper.mapResponse("scac", "locale", cmaResponse);
        assertEquals(2, inttraResponse.getValueAddedServiceProducts().size());
    }

    @Test
    public void testResponseSortOrder() throws IOException {
        CmaValueAddedServiceResponse cmaResponse = OBJECT_MAPPER.readValue(CMA_SORT_RESPONSE, CmaValueAddedServiceResponse.class);
        String containerCode = cmaResponse.getCargoPricedVasList().get(0).getEquipmentSizeType();
        ContainerType containerType = createContainerType(containerCode);
        Mockito.when(
                containerTypeClient.getContainerType(Mockito.anyString())).thenReturn(containerType);
        CmaToInttraValuesAddedServiceResponseMapper cmaToInttraMapper = new CmaToInttraValuesAddedServiceResponseMapper(containerTypeClient, cmaAssetClient);
        ValueAddedServiceResponse inttraResponse = cmaToInttraMapper.mapResponse("scac", "locale", cmaResponse);

        assertEquals(9, inttraResponse.getValueAddedServiceProducts().size());

        ValueAddedServiceProduct vasProduct = inttraResponse.getValueAddedServiceProducts().get(0);
        assertEquals("Cargo Value Serenity", vasProduct.getName());
        assertEquals(3, vasProduct.getValueAddedServiceOffers().size());

        ValueAddedServiceOffer vasOffer = vasProduct.getValueAddedServiceOffers().get(0);
        assertEquals(Double.valueOf(49), vasOffer.getRate());
        vasOffer = vasProduct.getValueAddedServiceOffers().get(1);
        assertEquals(Double.valueOf(98), vasOffer.getRate());
        vasOffer = vasProduct.getValueAddedServiceOffers().get(2);
        assertEquals(Double.valueOf(.2), vasOffer.getRate());

        vasProduct = inttraResponse.getValueAddedServiceProducts().get(1);
        assertEquals("Rapid discharge", vasProduct.getName());
        assertEquals(2, vasProduct.getValueAddedServiceOffers().size());

        vasOffer = vasProduct.getValueAddedServiceOffers().get(0);
        assertEquals(Double.valueOf(425.0), vasOffer.getRate());
        vasOffer = vasProduct.getValueAddedServiceOffers().get(1);
        assertEquals(Double.valueOf(1725.0), vasOffer.getRate());

        vasProduct = inttraResponse.getValueAddedServiceProducts().get(2);
        assertEquals("SeaPriority", vasProduct.getName());
        assertEquals(1, vasProduct.getValueAddedServiceOffers().size());

        vasOffer = vasProduct.getValueAddedServiceOffers().get(0);
        assertEquals(Double.valueOf(150), vasOffer.getRate());

        vasProduct = inttraResponse.getValueAddedServiceProducts().get(3);
        assertEquals("Bar Locks", vasProduct.getName());
        assertEquals(1, vasProduct.getValueAddedServiceOffers().size());

        vasOffer = vasProduct.getValueAddedServiceOffers().get(0);
        assertEquals(Double.valueOf(300), vasOffer.getRate());

        vasProduct = inttraResponse.getValueAddedServiceProducts().get(4);
        assertEquals("Container Serenity", vasProduct.getName());
        assertEquals(1, vasProduct.getValueAddedServiceOffers().size());

        vasOffer = vasProduct.getValueAddedServiceOffers().get(0);
        assertEquals(Double.valueOf(25), vasOffer.getRate());

        vasProduct = inttraResponse.getValueAddedServiceProducts().get(5);
        assertEquals("Customs Clearance Destination", vasProduct.getName());
        assertEquals(1, vasProduct.getValueAddedServiceOffers().size());

        vasOffer = vasProduct.getValueAddedServiceOffers().get(0);
        assertEquals(Double.valueOf(75), vasOffer.getRate());

        vasProduct = inttraResponse.getValueAddedServiceProducts().get(6);
        assertEquals("Humidity Control", vasProduct.getName());
        assertEquals(1, vasProduct.getValueAddedServiceOffers().size());

        vasOffer = vasProduct.getValueAddedServiceOffers().get(0);
        assertEquals(Double.valueOf(150), vasOffer.getRate());

        vasProduct = inttraResponse.getValueAddedServiceProducts().get(7);
        assertEquals("Link up", vasProduct.getName());
        assertEquals(1, vasProduct.getValueAddedServiceOffers().size());

        vasOffer = vasProduct.getValueAddedServiceOffers().get(0);
        assertEquals(Double.valueOf(1234), vasOffer.getRate());

        vasProduct = inttraResponse.getValueAddedServiceProducts().get(8);
        assertEquals("Rapid rail", vasProduct.getName());
        assertEquals(1, vasProduct.getValueAddedServiceOffers().size());

        vasOffer = vasProduct.getValueAddedServiceOffers().get(0);
        assertEquals(Double.valueOf(500), vasOffer.getRate());
    }

    private String encode(String value) {
        if (value == null) {
            return null;
        }
        try {
            return URL + "/" + LOCALE + "/" + URLEncoder.encode(value, StandardCharsets.UTF_8.toString()).replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            return URL + "/" + LOCALE + "/" + value;
        }
    }
}