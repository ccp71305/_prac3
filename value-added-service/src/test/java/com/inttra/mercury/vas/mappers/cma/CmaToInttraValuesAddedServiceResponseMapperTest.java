package com.inttra.mercury.vas.mappers.cma;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.vas.client.cma.CmaAssetClient;
import com.inttra.mercury.vas.config.ExternalValueAddedServiceDefinition;
import com.inttra.mercury.vas.model.cma.CargoPricedVas;
import com.inttra.mercury.vas.model.cma.CmaValueAddedServiceResponse;
import com.inttra.mercury.vas.model.cma.PricedVas;
import com.inttra.mercury.vas.model.inttra.ContainerPricedOffer;
import com.inttra.mercury.vas.model.inttra.PricedOffer;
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
        CmaToInttraValuesAddedServiceResponseMapper cmaToInttraMapper = new CmaToInttraValuesAddedServiceResponseMapper(containerTypeClient, cmaAssetClient);
        ValueAddedServiceResponse inttraResponse = cmaToInttraMapper.mapResponse("scac", LOCALE, cmaResponse);
        PricedVas cmatBlPricedVas = cmaResponse.getBlPricedVasList().get(0);
        PricedOffer inttraPricedOffer = inttraResponse.getPricedOffers().get(0);
        assertEquals(cmatBlPricedVas.getQuantity(), inttraPricedOffer.getQuantity());
        assertEquals(cmatBlPricedVas.getCurrencyCode(), inttraPricedOffer.getCurrencyCode());
        assertEquals(cmatBlPricedVas.getRate(), inttraPricedOffer.getRate());
        assertEquals(cmatBlPricedVas.getAmount(), inttraPricedOffer.getAmount());
        assertEquals(cmatBlPricedVas.getTaxCode(), inttraPricedOffer.getTaxCode());
        assertEquals(cmatBlPricedVas.getTaxRate(), inttraPricedOffer.getTaxRate());
        assertEquals(cmatBlPricedVas.getTaxName(), inttraPricedOffer.getTaxName());
        assertEquals(cmatBlPricedVas.getCurrencyName(), inttraPricedOffer.getCurrencyName());
        assertEquals(cmatBlPricedVas.getChargeCode(), inttraPricedOffer.getChargeCode());
        assertEquals(cmatBlPricedVas.getProductName(), inttraPricedOffer.getProductName());
        assertEquals(cmatBlPricedVas.getProductDescription(), inttraPricedOffer.getProductDescription());
        assertEquals(cmatBlPricedVas.getProductShortDescription(), inttraPricedOffer.getProductShortDescription());
        assertEquals(encode(cmatBlPricedVas.getProductMainImageUrl()), inttraPricedOffer.getProductMainImageUrl());
        assertEquals(encode(cmatBlPricedVas.getProductFlyerUrl()), inttraPricedOffer.getProductFlyerUrl());
        assertEquals(cmatBlPricedVas.isBestSeller(), inttraPricedOffer.isBestSeller());
        assertEquals(cmatBlPricedVas.getContactEmail(), inttraPricedOffer.getContactEmail());
        assertEquals(cmatBlPricedVas.isFeatured(), inttraPricedOffer.isFeatured());
        assertEquals(encode(cmatBlPricedVas.getTermsAndConditionsUrl()), inttraPricedOffer.getTermsAndConditionsUrl());
        assertEquals(cmatBlPricedVas.isSubscribable(), inttraPricedOffer.isSubscribable());
        assertEquals(cmatBlPricedVas.getSubscriptionMode().name(), inttraPricedOffer.getSubscriptionMode());
        assertEquals(cmatBlPricedVas.getFamily(), inttraPricedOffer.getFamily());
        assertEquals(cmatBlPricedVas.getVariantName(), inttraPricedOffer.getVariantName());
        assertEquals(cmatBlPricedVas.getVariantDescription(), inttraPricedOffer.getVariantDescription());

        CargoPricedVas cmatContainerPricedVas = cmaResponse.getCargoPricedVasList().get(0);
        ContainerPricedOffer inttraContainerPricedOffer = inttraResponse.getContainerPricedOffers().get(0);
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
        assertEquals(cmatContainerPricedVas.getProductName(), inttraContainerPricedOffer.getProductName());
        assertEquals(cmatContainerPricedVas.getProductDescription(), inttraContainerPricedOffer.getProductDescription());
        assertEquals(cmatContainerPricedVas.getProductShortDescription(), inttraContainerPricedOffer.getProductShortDescription());
        assertEquals(encode(cmatContainerPricedVas.getProductMainImageUrl()), inttraContainerPricedOffer.getProductMainImageUrl());
        assertEquals(encode(cmatContainerPricedVas.getProductFlyerUrl()), inttraContainerPricedOffer.getProductFlyerUrl());
        assertEquals(cmatContainerPricedVas.isBestSeller(), inttraContainerPricedOffer.isBestSeller());
        assertEquals(cmatContainerPricedVas.getContactEmail(), inttraContainerPricedOffer.getContactEmail());
        assertEquals(cmatContainerPricedVas.isFeatured(), inttraContainerPricedOffer.isFeatured());
        assertEquals(encode(cmatContainerPricedVas.getTermsAndConditionsUrl()), inttraContainerPricedOffer.getTermsAndConditionsUrl());
        assertEquals(cmatContainerPricedVas.isSubscribable(), inttraContainerPricedOffer.isSubscribable());
        assertEquals(cmatContainerPricedVas.getSubscriptionMode().name(), inttraContainerPricedOffer.getSubscriptionMode());
        assertEquals(cmatContainerPricedVas.getFamily(), inttraContainerPricedOffer.getFamily());
        assertEquals(cmatBlPricedVas.getVariantName(), inttraPricedOffer.getVariantName());
        assertEquals(cmatBlPricedVas.getVariantDescription(), inttraPricedOffer.getVariantDescription());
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
        assertEquals(0, inttraResponse.getContainerPricedOffers().size());
        assertEquals(1, inttraResponse.getPricedOffers().size());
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