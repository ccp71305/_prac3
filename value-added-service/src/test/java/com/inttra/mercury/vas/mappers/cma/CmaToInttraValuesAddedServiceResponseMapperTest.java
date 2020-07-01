package com.inttra.mercury.vas.mappers.cma;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.vas.client.cma.CmaAssetClient;
import com.inttra.mercury.vas.config.ExternalValueAddedServiceDefinition;
import com.inttra.mercury.vas.model.cma.CargoPricedVas;
import com.inttra.mercury.vas.model.cma.CmaValueAddedServiceResponse;
import com.inttra.mercury.vas.model.cma.PricedVas;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceOffer;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceProduct;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import com.inttra.mercury.vas.networkservices.container.model.ContainerType;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static com.inttra.mercury.vas.TestUtil.createContainerType;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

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
            "   \"productFlyer\": null,\n" +
            "   \"bestSeller\": false,\n" +
            "   \"contactEmail\": null,\n" +
            "   \"featured\": true,\n" +
            "   \"termsAndConditions\": \"Cargo value serenity - TC English -  20190205.pdf\",\n" +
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
            "   \"equipmentSizeType\": \"40ST\"\n" +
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
            "   \"productFlyer\": null,\n" +
            "   \"bestSeller\": false,\n" +
            "   \"contactEmail\": null,\n" +
            "   \"featured\": true,\n" +
            "   \"termsAndConditions\": \"Cargo value serenity - TC English -  20190205.pdf\",\n" +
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
            "   \"termsAndConditions\": \"Cargo value serenity - TC English -  20190205.pdf\",\n" +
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
            "   \"equipmentSizeType\": \"40ST\"\n" +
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
            "   \"termsAndConditions\": \"Cargo value serenity - TC English -  20190205.pdf\",\n" +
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
    private final static ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private final static String URL = "url";
    private final static String LOCALE = "locale";

    @Mocked
    ContainerTypeClient containerTypeClient;

    CmaAssetClient cmaAssetClient;

    @Before
    public void setup() {
        ExternalValueAddedServiceDefinition cmaAssetDef = new ExternalValueAddedServiceDefinition();
        cmaAssetDef.setUri(URL);
        cmaAssetClient = new CmaAssetClient(cmaAssetDef);
    }

    @Test
    public void mapResponseValid() throws IOException {
        CmaValueAddedServiceResponse cmaResponse = OBJECT_MAPPER.readValue(CMA_RESPONSE, CmaValueAddedServiceResponse.class);
        String containerCode  =  cmaResponse.getCargoPricedVasList().get(0).getEquipmentSizeType();
        ContainerType containerType = createContainerType(containerCode);
        new Expectations() {{
            containerTypeClient.getContainerType(anyString);
            result = containerType;
        }};
        PricedVas cmaBlPricedVas = cmaResponse.getBlPricedVasList().get(0);
        CargoPricedVas cmatContainerPricedVas = cmaResponse.getCargoPricedVasList().get(0);
        CmaToInttraValuesAddedServiceResponseMapper cmaToInttraMapper = new CmaToInttraValuesAddedServiceResponseMapper(containerTypeClient, cmaAssetClient);
        ValueAddedServiceResponse inttraResponse = cmaToInttraMapper.mapResponse("scac", LOCALE, cmaResponse);

        assertEquals(1, inttraResponse.getValueAddedServiceProducts().size());
        ValueAddedServiceProduct inttraProduct = inttraResponse.getValueAddedServiceProducts().get(0);
        assertNotNull(inttraProduct);

        assertEquals("scac", inttraProduct.getScac());
        assertEquals(cmaBlPricedVas.getProductName(), inttraProduct.getName());
        assertEquals(cmaBlPricedVas.getProductDescription(), inttraProduct.getDescription());
        assertEquals(cmaBlPricedVas.getProductShortDescription(), inttraProduct.getShortDescription());
        assertEquals(encode(cmaBlPricedVas.getProductMainImageUrl()), inttraProduct.getMainImageUrl());
        assertEquals(encode(cmaBlPricedVas.getProductFlyerUrl()), inttraProduct.getFlyerUrl());
        assertEquals(2, inttraResponse.getValueAddedServiceProducts().get(0).getValueAddedServiceOffers().size());

        ValueAddedServiceOffer inttraPricedOffer = inttraProduct.getValueAddedServiceOffers()
                .stream()
                .filter(offer -> offer.getChargeCode().equalsIgnoreCase("CVS00" ))
                .findFirst()
                .orElse(null);

        assertNotNull(inttraPricedOffer);
        assertEquals(cmaBlPricedVas.getQuantity(), inttraPricedOffer.getQuantity());
        assertEquals(cmaBlPricedVas.getCurrencyCode(), inttraPricedOffer.getCurrencyCode());
        assertEquals(cmaBlPricedVas.getRate(), inttraPricedOffer.getRate());
        assertEquals(cmaBlPricedVas.getAmount(), inttraPricedOffer.getAmount());
        assertEquals(cmaBlPricedVas.getTaxCode(), inttraPricedOffer.getTaxCode());
        assertEquals(cmaBlPricedVas.getTaxRate(), inttraPricedOffer.getTaxRate());
        assertEquals(cmaBlPricedVas.getTaxName(), inttraPricedOffer.getTaxName());
        assertEquals(cmaBlPricedVas.getCurrencyName(), inttraPricedOffer.getCurrencyName());
        assertEquals(cmaBlPricedVas.getChargeCode(), inttraPricedOffer.getChargeCode());
        assertEquals(cmaBlPricedVas.isBestSeller(), inttraPricedOffer.isBestSeller());
        assertEquals(cmaBlPricedVas.getContactEmail(), inttraPricedOffer.getContactEmail());
        assertEquals(cmaBlPricedVas.isFeatured(), inttraPricedOffer.isFeatured());
        assertEquals(encode(cmaBlPricedVas.getTermsAndConditionsUrl()), inttraPricedOffer.getTermsAndConditionsUrl());
        assertEquals(cmaBlPricedVas.isSubscribable(), inttraPricedOffer.isSubscribable());
        assertEquals(cmaBlPricedVas.getSubscriptionMode().name(), inttraPricedOffer.getSubscriptionMode());
        assertEquals(cmaBlPricedVas.getFamily(), inttraPricedOffer.getFamily());
        assertEquals(cmaBlPricedVas.getVariantName(), inttraPricedOffer.getVariantName());
        assertEquals(cmaBlPricedVas.getVariantDescription(), inttraPricedOffer.getVariantDescription());

        ValueAddedServiceOffer inttraContainerPricedOffer = inttraProduct.getValueAddedServiceOffers()
                .stream()
                .filter(offer -> offer.getChargeCode().equalsIgnoreCase("CVS01" ))
                .findFirst()
                .orElse(null);
        assertNotNull(inttraContainerPricedOffer);
        assertEquals(cmatContainerPricedVas.getEquipmentSizeType(), inttraContainerPricedOffer.getContainerIsoCode());
        assertEquals(cmatContainerPricedVas.getQuantity(), inttraContainerPricedOffer.getQuantity());
        assertEquals(cmatContainerPricedVas.getCurrencyCode(), inttraContainerPricedOffer.getCurrencyCode());
        assertEquals(cmatContainerPricedVas.getRate(), inttraContainerPricedOffer.getRate());
        assertEquals(cmatContainerPricedVas.getAmount(), inttraContainerPricedOffer.getAmount());
        assertEquals(cmatContainerPricedVas.getTaxCode(), inttraContainerPricedOffer.getTaxCode());
        assertEquals(cmatContainerPricedVas.getTaxRate(), inttraContainerPricedOffer.getTaxRate());
        assertEquals(cmatContainerPricedVas.getTaxName(), inttraContainerPricedOffer.getTaxName());
        assertEquals(cmatContainerPricedVas.getCurrencyName(), inttraContainerPricedOffer.getCurrencyName());
        assertEquals(cmatContainerPricedVas.getChargeCode(), inttraContainerPricedOffer.getChargeCode());
        assertEquals(cmatContainerPricedVas.isBestSeller(), inttraContainerPricedOffer.isBestSeller());
        assertEquals(cmatContainerPricedVas.getContactEmail(), inttraContainerPricedOffer.getContactEmail());
        assertEquals(cmatContainerPricedVas.isFeatured(), inttraContainerPricedOffer.isFeatured());
        assertEquals(encode(cmatContainerPricedVas.getTermsAndConditionsUrl()), inttraContainerPricedOffer.getTermsAndConditionsUrl());
        assertEquals(cmatContainerPricedVas.isSubscribable(), inttraContainerPricedOffer.isSubscribable());
        assertEquals(cmatContainerPricedVas.getSubscriptionMode().name(), inttraContainerPricedOffer.getSubscriptionMode());
        assertEquals(cmatContainerPricedVas.getFamily(), inttraContainerPricedOffer.getFamily());
        assertEquals(cmatContainerPricedVas.getVariantName(), inttraContainerPricedOffer.getVariantName());
        assertEquals(cmatContainerPricedVas.getVariantDescription(), inttraContainerPricedOffer.getVariantDescription());
    }

    @Test
    public void mapResponseInvalidContainerType() throws IOException {
        CmaValueAddedServiceResponse cmaResponse = OBJECT_MAPPER.readValue(CMA_RESPONSE, CmaValueAddedServiceResponse.class);
        String containerCode  =  cmaResponse.getCargoPricedVasList().get(0).getEquipmentSizeType();
        new Expectations() {{
            containerTypeClient.getContainerType(anyString);
            result = null;
        }};
        CmaToInttraValuesAddedServiceResponseMapper cmaToInttraMapper = new CmaToInttraValuesAddedServiceResponseMapper(containerTypeClient, cmaAssetClient);
        ValueAddedServiceResponse inttraResponse = cmaToInttraMapper.mapResponse("scac", "locale", cmaResponse);
        ValueAddedServiceProduct inttraProduct = inttraResponse.getValueAddedServiceProducts().get(0);

        ValueAddedServiceOffer inttraPricedOffer = inttraProduct.getValueAddedServiceOffers()
                .stream()
                .filter(offer -> offer.getChargeCode().equalsIgnoreCase("CVS00" ))
                .findFirst()
                .orElse(null);

        assertNotNull(inttraPricedOffer);

        ValueAddedServiceOffer inttraContainerPricedOffer = inttraProduct.getValueAddedServiceOffers()
                .stream()
                .filter(offer -> offer.getChargeCode().equalsIgnoreCase("CVS01" ))
                .findFirst()
                .orElse(null);
        assertNull(inttraContainerPricedOffer);
    }

    @Test
    public void mapResponseTwoProducts() throws IOException {
        CmaValueAddedServiceResponse cmaResponse = OBJECT_MAPPER.readValue(CMA_RESPONSE_WITH_TWO_PRODUCTS, CmaValueAddedServiceResponse.class);
        String containerCode  =  cmaResponse.getCargoPricedVasList().get(0).getEquipmentSizeType();
        ContainerType containerType = createContainerType(containerCode);
        new Expectations() {{
            containerTypeClient.getContainerType(anyString);
            result = containerType;
        }};
        CmaToInttraValuesAddedServiceResponseMapper cmaToInttraMapper = new CmaToInttraValuesAddedServiceResponseMapper(containerTypeClient, cmaAssetClient);
        ValueAddedServiceResponse inttraResponse = cmaToInttraMapper.mapResponse("scac", "locale", cmaResponse);
        assertEquals(2, inttraResponse.getValueAddedServiceProducts().size());
    }

    private String encode(String value) {
        if (value == null) {
            return null;
        }
        try {
            return URL + "/" + LOCALE + "/" + URLEncoder.encode(value, StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException e) {
            return URL + "/" + LOCALE + "/" + value;
        }
    }
}