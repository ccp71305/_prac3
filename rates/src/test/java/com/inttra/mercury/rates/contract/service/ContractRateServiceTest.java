package com.inttra.mercury.rates.contract.service;

import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.inttra.mercury.rates.common.SharedUtil;
import com.inttra.mercury.rates.contract.client.TMClient;
import com.inttra.mercury.rates.contract.model.inttra.CalculationError;
import com.inttra.mercury.rates.contract.model.inttra.ContractRate;
import com.inttra.mercury.rates.contract.model.inttra.FreightCalculation;
import com.inttra.mercury.rates.contract.model.inttra.Rule;
import com.inttra.mercury.rates.contract.model.tm.BatchFreightCalculationList;
import com.inttra.mercury.rates.contract.model.tm.TMContainer;
import com.inttra.mercury.rates.contract.model.tm.TMContainerDetail;
import com.inttra.mercury.rates.networkservices.geography.GeographyClient;
import com.inttra.mercury.rates.networkservices.geography.model.Geography;
import com.inttra.mercury.rates.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.rates.networkservices.subscription.SubscriptionClient;
import com.inttra.mercury.rates.networkservices.subscription.Action;
import com.inttra.mercury.rates.networkservices.subscription.ActionParameter;
import com.inttra.mercury.rates.networkservices.subscription.ActionParameterType;
import com.inttra.mercury.rates.networkservices.subscription.ActionType;
import com.inttra.mercury.rates.networkservices.subscription.RatesParameters;
import com.inttra.mercury.rates.networkservices.subscription.Subscription;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import org.junit.Test;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class ContractRateServiceTest {
    private final String xmlResponse = "<BatchFreightCalculationList>\n" +
            " <FreightCalculationList>\n" +
            "  <Reference_ID><![CDATA[1579272955]]></Reference_ID>\n" +
            "  <CreateDate>20200117</CreateDate>\n" +
            "  <UserOrganizationNum>666666</UserOrganizationNum>\n" +
            "  <UserOrganizationName><![CDATA[MDISHIPPER]]></UserOrganizationName>\n" +
            "  <UserId>REUIINTTRA</UserId>\n" +
            "  <QuoteNum>0</QuoteNum>\n" +
            "  <QuoteState></QuoteState>\n" +
            "  <CustomerName><![CDATA[]]></CustomerName>\n" +
            "  <Fax></Fax>\n" +
            "  <Phone></Phone>\n" +
            "  <E-mail><![CDATA[]]></E-mail>\n" +
            "  <ContactName><![CDATA[]]></ContactName>\n" +
            "  <ExpirationDate>0</ExpirationDate>\n" +
            "  <FreightCalculations>\n" +
            "   <FreightCalculation>\n" +
            "    <OrganizationNum>555555</OrganizationNum>\n" +
            "    <OrganizationName>TEST</OrganizationName>\n" +
            "    <TariffID>100</TariffID>\n" +
            "    <TariffType>CR</TariffType>\n" +
            "    <TariffCurrency>USD</TariffCurrency>\n" +
            "    <ContractName>HP2001-A</ContractName>\n" +
            "    <AccessDate>20200117</AccessDate>\n" +
            "    <CommodityCategoryNum>110110</CommodityCategoryNum>\n" +
            "    <CommoditySequenceNum>0003</CommoditySequenceNum>\n" +
            "    <CommodityDescription><![CDATA[GENERAL DEPARTMENT STORE MERCHANDISE]]></CommodityDescription>\n" +
            "    <TLINum>0002</TLINum>\n" +
            "    <TLIEffectiveDate>20200116</TLIEffectiveDate>\n" +
            "    <TLIExpirationDate>20211231</TLIExpirationDate>\n" +
            "    <Count1>0</Count1>\n" +
            "    <CountUM>PCS</CountUM>\n" +
            "    <RatedCount>0</RatedCount>\n" +
            "    <RatedCountUM>PCS</RatedCountUM>\n" +
            "    <Height>0.00</Height>\n" +
            "    <HeightUM></HeightUM>\n" +
            "    <Length>0.00</Length>\n" +
            "    <LengthUM></LengthUM>\n" +
            "    <ThousandBoardFeet>0.000</ThousandBoardFeet>\n" +
            "    <RatedThousandBoard>0.000</RatedThousandBoard>\n" +
            "    <ActualValue>0.00</ActualValue>\n" +
            "    <RatedValue>0.00</RatedValue>\n" +
            "    <Volume>0.000</Volume>\n" +
            "    <VolumeUM>CBM</VolumeUM>\n" +
            "    <RatedVolume>0.000</RatedVolume>\n" +
            "    <RatedVolumeUM>CBM</RatedVolumeUM>\n" +
            "    <Weight>0.000</Weight>\n" +
            "    <WeightUM>KGS</WeightUM>\n" +
            "    <RatedWeight>0.000</RatedWeight>\n" +
            "    <RatedWeightUM>KGS</RatedWeightUM>\n" +
            "    <Width>0.00</Width>\n" +
            "    <WidthUM></WidthUM>\n" +
            "    <Count2>0</Count2>\n" +
            "    <ServiceType>YY</ServiceType>\n" +
            "    <ContainerSize>40</ContainerSize>\n" +
            "    <ContainerTemperatureCode></ContainerTemperatureCode>\n" +
            "    <ContainerType>PC</ContainerType>\n" +
            "    <PackagingType></PackagingType>\n" +
            "    <RateBasis>PC</RateBasis>\n" +
            "    <ShipperOwned>N</ShipperOwned>\n" +
            "    <StowageCode></StowageCode>\n" +
            "    <TransShip>N</TransShip>\n" +
            "    <StrippingMode>N/A</StrippingMode>\n" +
            "    <StuffingMode>N/A</StuffingMode>\n" +
            "    <HazardCode>N/A</HazardCode>\n" +
            "    <InlandDist>0.000</InlandDist>\n" +
            "    <OriginInlandDist>0.000</OriginInlandDist>\n" +
            "    <DestinationInlandDist>0.000</DestinationInlandDist>\n" +
            "    <OriginInlandMode>N/A</OriginInlandMode>\n" +
            "    <DestinationInlandMode>N/A</DestinationInlandMode>\n" +
            "    <CarrierCode></CarrierCode>\n" +
            "    <FreightForwarderCode>N/A</FreightForwarderCode>\n" +
            "    <Origin>DALIAN</Origin>\n" +
            "    <OriginCode>020823</OriginCode>\n" +
            "    <OriginType>P</OriginType>\n" +
            "    <OriginState></OriginState>\n" +
            "    <OriginStateCode></OriginStateCode>\n" +
            "    <OriginZip></OriginZip>\n" +
            "    <OriginCountry>CHINA</OriginCountry>\n" +
            "    <OriginVia></OriginVia>\n" +
            "    <OriginViaCode></OriginViaCode>\n" +
            "    <OriginViaState></OriginViaState>\n" +
            "    <OriginViaStateCode></OriginViaStateCode>\n" +
            "    <OriginViaZip></OriginViaZip>\n" +
            "    <OriginViaCountry></OriginViaCountry>\n" +
            "    <Destination>LOS ANGELES</Destination>\n" +
            "    <DestinationCode>323782</DestinationCode>\n" +
            "    <DestinationType>P</DestinationType>\n" +
            "    <DestinationState>CALIFORNIA</DestinationState>\n" +
            "    <DestinationStateCode>CA</DestinationStateCode>\n" +
            "    <DestinationZip></DestinationZip>\n" +
            "    <DestinationCountry>USA</DestinationCountry>\n" +
            "    <DestinationVia></DestinationVia>\n" +
            "    <DestinationViaCode></DestinationViaCode>\n" +
            "    <DestinationViaState></DestinationViaState>\n" +
            "    <DestinationViaStateCode></DestinationViaStateCode>\n" +
            "    <DestinationViaZip></DestinationViaZip>\n" +
            "    <DestinationViaCountry></DestinationViaCountry>\n" +
            "    <Incoterm></Incoterm>\n" +
            "    <RateType>S</RateType>\n" +
            "    <Carrier>HAPAG LLOYD</Carrier>\n" +
            "    <TransitTime>0</TransitTime>\n" +
            "    <LineCode></LineCode>\n" +
            "    <TransitTimeLocationCode></TransitTimeLocationCode>\n" +
            "    <VesselName></VesselName>\n" +
            "    <VoyageNumber></VoyageNumber>\n" +
            "    <DepartureDate>0</DepartureDate>\n" +
            "    <ArrivalDate>0</ArrivalDate>\n" +
            "    <WeightOrMeasure></WeightOrMeasure>\n" +
            "    <NumberOfContainers>1</NumberOfContainers>\n" +
            "    <TLIRate>2200.00</TLIRate>\n" +
            "    <TLIRateCurrency>USD</TLIRateCurrency>\n" +
            "    <ModifiedBOF></ModifiedBOF>\n" +
            "    <BOFPaymentTerm></BOFPaymentTerm>\n" +
            "    <BOFInTariffCurrency>2200.00</BOFInTariffCurrency>\n" +
            "    <AdjustedBOFInTariffCurrency>0.00</AdjustedBOFInTariffCurrency>\n" +
            "    <BOFAlternateCurrencyCode></BOFAlternateCurrencyCode>\n" +
            "    <BOFInAlternateCurrency>0.00</BOFInAlternateCurrency>\n" +
            "    <AdjustedBOFInAlternateCurrency>0.00</AdjustedBOFInAlternateCurrency>\n" +
            "    <Total>4236.03</Total>\n" +
            "    <PrepaidTotal>0.00</PrepaidTotal>\n" +
            "    <CollectTotal>0.00</CollectTotal>\n" +
            "    <AdjustedTotal>0.00</AdjustedTotal>\n" +
            "    <AdjustedPrepaidTotal>0.00</AdjustedPrepaidTotal>\n" +
            "    <AdjustedCollectTotal>0.00</AdjustedCollectTotal>\n" +
            "    <MarkupDescription></MarkupDescription>\n" +
            "    <ChangedLocation></ChangedLocation>\n" +
            "    <ChangedServiceCode></ChangedServiceCode>\n" +
            "    <ChangedCommodity></ChangedCommodity>\n" +
            "    <FlexAV1></FlexAV1>\n" +
            "    <CalculationErrors>\n" +
            "     <CalculationError>\n" +
            "      <Error><![CDATA[No payment profile was found.]]></Error>\n" +
            "     </CalculationError>\n" +
            "    </CalculationErrors>\n" +
            "    <Rules>\n" +
            "     <Rule>\n" +
            "      <OrganizationNum>881010</OrganizationNum>\n" +
            "      <OrganizationName><![CDATA[HAPAG]]></OrganizationName>\n" +
            "      <TariffID>011</TariffID>\n" +
            "      <RuleNum>002</RuleNum>\n" +
            "      <SubRule>C</SubRule>\n" +
            "      <RuleTitle><![CDATA[PSS - Peak Season Surcharge]]></RuleTitle>\n" +
            "      <SpecialChargeID>000000000</SpecialChargeID>\n" +
            "      <ConditionNum>4</ConditionNum>\n" +
            "      <CycleNum>25</CycleNum>\n" +
            "      <EffectiveDate>20130801</EffectiveDate>\n" +
            "      <TariffCurrencyCode>USD</TariffCurrencyCode>\n" +
            "      <ChargeAmountInTariffCurrency>400.00</ChargeAmountInTariffCurrency>\n" +
            "      <AdjustedChargeAmountInTariffCurrency>0.00</AdjustedChargeAmountInTariffCurrency>\n" +
            "      <AlternateCurrencyCode></AlternateCurrencyCode>\n" +
            "      <ChargeAmountInAlternateCurrency>0.00</ChargeAmountInAlternateCurrency>\n" +
            "      <AdjustedChargeAmountInAlternateCurrency>0.00</AdjustedChargeAmountInAlternateCurrency>\n" +
            "      <AddedToTotal>Y</AddedToTotal>\n" +
            "      <ChargePaymentTerm></ChargePaymentTerm>\n" +
            "      <UserDefinedCharge></UserDefinedCharge>\n" +
            "      <ModifiedCharge></ModifiedCharge>\n" +
            "     </Rule>\n" +
            "    </Rules>\n" +
            "    <SpecialCharges></SpecialCharges>\n" +
            "   </FreightCalculation>\n" +
            "  </FreightCalculations>\n" +
            " </FreightCalculationList>\n" +
            "</BatchFreightCalculationList>\n";

    private final String noDataResponse = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<BatchFreightCalculationList>\n" +
            "\t<RequestFreightCalculationFailed>\n" +
            "\t\t<ValidationErrors></ValidationErrors>\n" +
            "\t\t<SearchError>No rate was found</SearchError>\n" +
            "\t\t<RequestFreightCalculation>\n" +
            "\t\t\t<UserId>REUIINTTRA</UserId>\n" +
            "\t\t\t<Password>IN2OPAP</Password>\n" +
            "\t\t\t<AccessDate>20191204</AccessDate>\n" +
            "\t\t\t<Reference_ID>1575480244</Reference_ID>\n" +
            "\t\t\t<ContractName></ContractName>\n" +
            "\t\t\t<CommodityKeyword1>GDSMX</CommodityKeyword1>\n" +
            "\t\t\t<LogicalConnection1></LogicalConnection1>\n" +
            "\t\t\t<CommodityKeyword2></CommodityKeyword2>\n" +
            "\t\t\t<LogicalConnection2></LogicalConnection2>\n" +
            "\t\t\t<CommodityKeyword3></CommodityKeyword3>\n" +
            "\t\t\t<ContainerSize>40</ContainerSize>\n" +
            "\t\t\t<ContainerType>PC</ContainerType>\n" +
            "\t\t\t<ContainerISO></ContainerISO>\n" +
            "\t\t\t<NumberOfContainers>1</NumberOfContainers>\n" +
            "\t\t\t<RateBasis></RateBasis>\n" +
            "\t\t\t<ServiceType></ServiceType>\n" +
            "\t\t\t<ContainerTemperatureCode></ContainerTemperatureCode>\n" +
            "\t\t\t<PackagingType></PackagingType>\n" +
            "\t\t\t<StrippingMode></StrippingMode>\n" +
            "\t\t\t<StuffingMode></StuffingMode>\n" +
            "\t\t\t<StowageCode></StowageCode>\n" +
            "\t\t\t<FreightForwarderCode></FreightForwarderCode>\n" +
            "\t\t\t<HazardCode></HazardCode>\n" +
            "\t\t\t<TransShip></TransShip>\n" +
            "\t\t\t<ShipperOwned></ShipperOwned>\n" +
            "\t\t\t<CarrierCode></CarrierCode>\n" +
            "\t\t\t<ActualMBF></ActualMBF>\n" +
            "\t\t\t<ActualValue></ActualValue>\n" +
            "\t\t\t<Length></Length>\n" +
            "\t\t\t<LengthUM></LengthUM>\n" +
            "\t\t\t<Width></Width>\n" +
            "\t\t\t<WidthUM></WidthUM>\n" +
            "\t\t\t<Height></Height>\n" +
            "\t\t\t<HeightUM></HeightUM>\n" +
            "\t\t\t<Volume></Volume>\n" +
            "\t\t\t<VolumeUM></VolumeUM>\n" +
            "\t\t\t<Weight></Weight>\n" +
            "\t\t\t<WeightUM></WeightUM>\n" +
            "\t\t\t<PieceCount></PieceCount>\n" +
            "\t\t\t<PieceCountUM></PieceCountUM>\n" +
            "\t\t\t<OriginInlandMode></OriginInlandMode>\n" +
            "\t\t\t<DestinationInlandMode></DestinationInlandMode>\n" +
            "\t\t\t<OriginType>P</OriginType>\n" +
            "\t\t\t<Origin>Dalian</Origin>\n" +
            "\t\t\t<OriginCountry>CHINA</OriginCountry>\n" +
            "\t\t\t<OriginStateCode></OriginStateCode>\n" +
            "\t\t\t<OriginZip></OriginZip>\n" +
            "\t\t\t<OriginVia></OriginVia>\n" +
            "\t\t\t<OriginViaCountry></OriginViaCountry>\n" +
            "\t\t\t<OriginViaStateCode></OriginViaStateCode>\n" +
            "\t\t\t<DestinationType>P</DestinationType>\n" +
            "\t\t\t<Destination>Antwerpen</Destination>\n" +
            "\t\t\t<DestinationCountry>BELGIUM</DestinationCountry>\n" +
            "\t\t\t<DestinationStateCode></DestinationStateCode>\n" +
            "\t\t\t<DestinationZip></DestinationZip>\n" +
            "\t\t\t<DestinationVia></DestinationVia>\n" +
            "\t\t\t<DestinationViaCountry></DestinationViaCountry>\n" +
            "\t\t\t<DestinationViaStateCode></DestinationViaStateCode>\n" +
            "\t\t\t<OrgorScac></OrgorScac>\n" +
            "\t\t\t<TariffNumber></TariffNumber>\n" +
            "\t\t\t<CommodityNumber></CommodityNumber>\n" +
            "\t\t\t<LineCodeKeyword1></LineCodeKeyword1>\n" +
            "\t\t\t<LineCodeLogicalConnection1></LineCodeLogicalConnection1>\n" +
            "\t\t\t<LineCodeKeyword2></LineCodeKeyword2>\n" +
            "\t\t\t<LineCodeLogicalConnection2></LineCodeLogicalConnection2>\n" +
            "\t\t\t<LineCodeKeyword3></LineCodeKeyword3>\n" +
            "\t\t\t<Incoterm></Incoterm>\n" +
            "\t\t\t<RateType></RateType>\n" +
            "\t\t\t<TLINum></TLINum>\n" +
            "\t\t</RequestFreightCalculation>\n" +
            "\t</RequestFreightCalculationFailed>\n" +
            "</BatchFreightCalculationList>";

    private final XmlMapper XML_MAPPER = new XmlMapper();

    public ContractRateServiceTest() {
        XML_MAPPER.setPropertyNamingStrategy(PropertyNamingStrategy.UPPER_CAMEL_CASE);
        JavaTimeModule timeModule = new JavaTimeModule();
        timeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(DateTimeFormatter.ofPattern("yyyyMMdd")));
        timeModule.addSerializer(LocalDate.class, new LocalDateSerializer(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        XML_MAPPER.registerModule(timeModule);
        XML_MAPPER.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    private BatchFreightCalculationList getBatchFreightCalculationList(String xmlPayload) {
        try {
             return XML_MAPPER.readValue(xmlPayload, BatchFreightCalculationList.class);
        } catch (IOException e) {
            return null;
        }
    }

    @Test
    public void validRequestResponseHappyFlow(@Mocked GeographyClient geographyClient,
                                              @Mocked NetworkParticipantClient networkParticipantClient,
                                              @Mocked SubscriptionClient subscriptionClient,
                                              @Mocked TMClient tmClient,
                                              @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        BatchFreightCalculationList batchFreightCalculationList = getBatchFreightCalculationList(xmlResponse);
        Geography geography = createGeography();
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("PC", "20");
        String isoCode = "4310";
        String containerRequest = "1x" + isoCode;
        String commodity = "GDSM";
        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); result = tmContainer1;
            geographyClient.getLocationByUncode(anyString); result = geography;
            networkParticipantClient.getByInttraCompanyId(anyInt); result = networkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean); result = subscription;
            tmClient.submitRequest((Subscription)any, anyString, (TMContainerDetail)any, (Geography)any, (Geography) any); result = batchFreightCalculationList;
        }};

        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        List<ContractRate> result = contractRateService.getRates(1000, commodity, containerRequest, "CNDAL", "BEANR");

        // Verify ContractRate properties
        assertEquals(1, result.size());
        ContractRate contractRate = result.get(0);
        assertEquals("1579272955", contractRate.getReferenceId());
        assertEquals(LocalDate.of(2020, 1, 17), contractRate.getCreateDate());
        assertEquals(Integer.valueOf(0), contractRate.getQuoteNum());
        assertEquals("", contractRate.getQuoteState());
        assertEquals("", contractRate.getCustomerName());
        assertEquals("", contractRate.getFax());
        assertEquals("", contractRate.getPhone());
        assertEquals("", contractRate.getEmail());
        assertEquals("", contractRate.getContactName());
        assertNull(contractRate.getExpirationDate());

        // Verify FreightCalculation properties
        assertEquals(1, contractRate.getFreightCalculations().size());
        FreightCalculation rate = contractRate.getFreightCalculations().get(0);
        assertEquals("555555", rate.getOrganizationNum());
        assertEquals("TEST", rate.getOrganizationName());
        assertEquals("100", rate.getTariffID());
        assertEquals("CR", rate.getTariffType());
        assertEquals("USD", rate.getTariffCurrency());
        assertEquals("HP2001-A", rate.getContractName());
        assertEquals(LocalDate.of(2020, 1, 17), rate.getAccessDate());
        assertEquals("110110", rate.getCommodityCategoryNum());
        assertEquals("0003", rate.getCommoditySequenceNum());
        assertEquals("GENERAL DEPARTMENT STORE MERCHANDISE", rate.getCommodityDescription());
        assertEquals("0002", rate.getTliNum());
        assertEquals(LocalDate.of(2020, 1, 16), rate.getTliEffectiveDate());
        assertEquals(LocalDate.of(2021, 12, 31), rate.getTliExpirationDate());
        assertEquals(Float.valueOf(0), rate.getCount1());
        assertEquals("PCS", rate.getCountUM());
        assertEquals(Float.valueOf(0), rate.getRatedCount());
        assertEquals("PCS", rate.getRatedCountUM());
        assertEquals(Float.valueOf(0), rate.getHeight());
        assertEquals("", rate.getHeightUM());
        assertEquals(Float.valueOf(0), rate.getLength());
        assertEquals("", rate.getLengthUM());
        assertEquals(Float.valueOf(0), rate.getThousandBoardFeet());
        assertEquals(Float.valueOf(0), rate.getRatedThousandBoard());
        assertEquals(Float.valueOf(0), rate.getActualValue());
        assertEquals(Float.valueOf(0), rate.getRatedValue());
        assertEquals(Float.valueOf(0), rate.getVolume());
        assertEquals("CBM", rate.getVolumeUM());
        assertEquals(Float.valueOf(0), rate.getRatedVolume());
        assertEquals("CBM", rate.getRatedVolumeUM());
        assertEquals(Float.valueOf(0), rate.getWeight());
        assertEquals("KGS", rate.getWeightUM());
        assertEquals(Float.valueOf(0), rate.getRatedWeight());
        assertEquals("KGS", rate.getRatedWeightUM());
        assertEquals(Float.valueOf(0), rate.getWidth());
        assertEquals("", rate.getWidthUM());
        assertEquals(Integer.valueOf(0), rate.getCount2());
        assertEquals("YY", rate.getServiceType());
        assertEquals("40", rate.getContainerSize());
        assertEquals("", rate.getContainerTemperatureCode());
        assertEquals("PC", rate.getContainerType());
        assertEquals("", rate.getPackagingType());
        assertEquals("PC", rate.getRateBasis());
        assertEquals("N", rate.getShipperOwned());
        assertEquals("", rate.getStowageCode());
        assertEquals("N", rate.getTransShip());
        assertEquals("N/A", rate.getStrippingMode());
        assertEquals("N/A", rate.getStuffingMode());
        assertEquals("N/A", rate.getHazardCode());
        assertEquals(Float.valueOf(0), rate.getInlandDist());
        assertEquals(Float.valueOf(0), rate.getOriginInlandDist());
        assertEquals(Float.valueOf(0), rate.getDestinationInlandDist());
        assertEquals("N/A", rate.getOriginInlandMode());
        assertEquals("N/A", rate.getDestinationInlandMode());
        assertEquals("", rate.getCarrierCode());
        assertEquals("N/A", rate.getFreightForwarderCode());
        assertEquals("DALIAN", rate.getOrigin());
        assertEquals(geography.getUnLocode(), rate.getOriginUnloc());
        assertEquals("020823", rate.getOriginCode());
        assertEquals("P", rate.getOriginType());
        assertEquals("", rate.getOriginState());
        assertEquals("", rate.getOriginStateCode());
        assertEquals("", rate.getOriginZip());
        assertEquals("CHINA", rate.getOriginCountry());
        assertEquals("", rate.getOriginVia());
        assertEquals("", rate.getOriginViaCode());
        assertEquals("", rate.getOriginViaState());
        assertEquals("", rate.getOriginViaStateCode());
        assertEquals("", rate.getOriginViaZip());
        assertEquals("", rate.getOriginViaCountry());
        assertEquals("LOS ANGELES", rate.getDestination());
        assertEquals(geography.getUnLocode(), rate.getDestinationUnloc());
        assertEquals("323782", rate.getDestinationCode());
        assertEquals("P", rate.getDestinationType());
        assertEquals("CALIFORNIA", rate.getDestinationState());
        assertEquals("CA", rate.getDestinationStateCode());
        assertEquals("", rate.getDestinationZip());
        assertEquals("USA", rate.getDestinationCountry());
        assertEquals("", rate.getDestinationVia());
        assertEquals("", rate.getDestinationViaCode());
        assertEquals("", rate.getDestinationViaState());
        assertEquals("", rate.getDestinationViaStateCode());
        assertEquals("", rate.getDestinationViaZip());
        assertEquals("", rate.getDestinationViaCountry());
        assertEquals("", rate.getIncoterm());
        assertEquals("S", rate.getRateType());
        assertEquals("HAPAG LLOYD", rate.getCarrier());
        assertEquals("HLCU", rate.getCarrierScac());
        assertEquals("0", rate.getTransitTime());
        assertEquals("", rate.getLineCode());
        assertEquals("", rate.getTransitTimeLocationCode());
        assertEquals("", rate.getVesselName());
        assertEquals("", rate.getVoyageNumber());
        assertNull(rate.getDepartureDate());
        assertNull(rate.getArrivalDate());
        assertEquals("", rate.getWeightOrMeasure());
        assertEquals(Integer.valueOf(1), rate.getNumberOfContainers());
        assertEquals(Float.valueOf(2200), rate.getTliRate());
        assertEquals("USD", rate.getTliRateCurrency());
        assertEquals("", rate.getModifiedBOF());
        assertEquals("", rate.getBufPaymentTerm());
        assertEquals(Float.valueOf(2200), rate.getBufInTariffCurrency());
        assertEquals(Float.valueOf(0), rate.getAdjustedBOFInTariffCurrency());
        assertEquals("", rate.getBufAlternateCurrencyCode());
        assertEquals(Float.valueOf(0), rate.getBufInAlternateCurrency());
        assertEquals(Float.valueOf(0), rate.getAdjustedBOFInAlternateCurrency());
        assertEquals(Float.valueOf(4236.03F), rate.getTotal());
        assertEquals(Float.valueOf(0), rate.getPrepaidTotal());
        assertEquals(Float.valueOf(0), rate.getCollectTotal());
        assertEquals(Float.valueOf(0), rate.getAdjustedTotal());
        assertEquals(Float.valueOf(0), rate.getAdjustedPrepaidTotal());
        assertEquals(Float.valueOf(0), rate.getAdjustedCollectTotal());
        assertEquals("", rate.getMarkupDescription());
        assertEquals("", rate.getChangedLocation());
        assertEquals("", rate.getChangedServiceCode());
        assertEquals("", rate.getChangedCommodity());
        assertEquals("", rate.getFlexAV1());
        assertNull(rate.getFlexAV2());
        assertNull(rate.getFlexAV3());
        assertNull(rate.getFlexAV4());
        assertNull(rate.getFlexAV5());
        assertNull(rate.getFlexAV6());
        assertNull(rate.getFlexAV7());
        assertNull(rate.getFlexAV8());
        assertNull(rate.getFlexAV9());
        assertNull(rate.getFlexAV10());
        assertEquals(isoCode, rate.getContainerISOCode());

        // Verify CalculationError properties
        assertEquals(1, rate.getCalculationErrors().size());
        CalculationError calculationError = rate.getCalculationErrors().get(0);
        assertEquals("No payment profile was found.", calculationError.getError());

        // Verify Rules
        assertEquals(1, rate.getRules().size());
        Rule rule = rate.getRules().get(0);
        assertEquals("881010", rule.getOrganizationNum());
        assertEquals("HAPAG", rule.getOrganizationName());
        assertEquals("011", rule.getTariffID());
        assertEquals("002", rule.getRuleNum());
        assertEquals("C", rule.getSubRule());
        assertEquals("PSS - Peak Season Surcharge", rule.getRuleTitle());
        assertEquals("000000000", rule.getSpecialChargeID());
        assertEquals(Integer.valueOf(4), rule.getConditionNum());
        assertEquals("25", rule.getCycleNum());
        assertEquals(LocalDate.of(2013, 8, 1), rule.getEffectiveDate());
        assertEquals("USD", rule.getTariffCurrencyCode());
        assertEquals(Float.valueOf(400.00F), rule.getChargeAmountInTariffCurrency());
        assertEquals(Float.valueOf(0), rule.getAdjustedChargeAmountInTariffCurrency());
        assertEquals("", rule.getAlternateCurrencyCode());
        assertEquals(Float.valueOf(0), rule.getChargeAmountInAlternateCurrency());
        assertEquals(Float.valueOf(0), rule.getAdjustedChargeAmountInAlternateCurrency());
        assertEquals("Y", rule.getAddedToTotal());
        assertEquals("", rule.getChargePaymentTerm());
        assertEquals("", rule.getUserDefinedCharge());
        assertEquals("", rule.getModifiedCharge());

        // Verify SpecialCharges
        assertNull(rate.getSpecialCharges());
    }

    @Test(expected = WebApplicationException.class)
    public void testInvalidDate(@Mocked GeographyClient geographyClient,
                                @Mocked NetworkParticipantClient networkParticipantClient,
                                @Mocked SubscriptionClient subscriptionClient,
                                @Mocked TMClient tmClient,
                                @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        BatchFreightCalculationList batchFreightCalculationList = getBatchFreightCalculationList(xmlResponse.replace("20130801", "20130899"));
        Geography geography = createGeography();
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("PC", "20");
        String isoCode = "4310";
        String containerRequest = "1x" + isoCode + ",1x40XX";
        String commodity = "GDSM";
        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); result = tmContainer1;
            geographyClient.getLocationByUncode(anyString); result = geography;
            networkParticipantClient.getByInttraCompanyId(anyInt); result = networkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean); result = subscription;
            tmClient.submitRequest((Subscription)any, anyString, (TMContainerDetail)any, (Geography)any, (Geography) any); result = batchFreightCalculationList;
        }};

        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        try {
            contractRateService.getRates(1000, commodity, containerRequest, "CNDAL", "BEANR");
        } catch (WebApplicationException e) {
            System.out.println("testInvalidDate:");
            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), e.getResponse().getStatus());
            throw e;
        }
        fail("should have thrown an exception");
    }

    @Test
    public void testMultipleCalls(@Mocked GeographyClient geographyClient,
                                  @Mocked NetworkParticipantClient networkParticipantClient,
                                  @Mocked SubscriptionClient subscriptionClient,
                                  @Mocked TMClient tmClient,
                                  @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        BatchFreightCalculationList batchFreightCalculationList = getBatchFreightCalculationList(xmlResponse);
        Geography geography = createGeography();
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("PC", "20");
        TMContainer tmContainer2 = new TMContainer("PC", "40");
        String isoCode = "4310";
        String containerRequest = "1x" + isoCode + ",1x40XX";
        String commodity = "GDSM";

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); returns(tmContainer1, tmContainer2);
            geographyClient.getLocationByUncode(anyString); result = geography;
            networkParticipantClient.getByInttraCompanyId(anyInt); result = networkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean); result = subscription;
            tmClient.submitRequest((Subscription)any, anyString, (TMContainerDetail)any, (Geography)any, (Geography) any); result = batchFreightCalculationList;
        }};

        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        List<ContractRate> result = contractRateService.getRates(1000, commodity, containerRequest, "CNDAL", "BEANR");

        // Verify ContractRate properties
        assertEquals(2, result.size());
    }

    @Test(expected = WebApplicationException.class)
    public void testMultipleCallsOneFail(@Mocked GeographyClient geographyClient,
                                         @Mocked NetworkParticipantClient networkParticipantClient,
                                         @Mocked SubscriptionClient subscriptionClient,
                                         @Mocked TMClient tmClient,
                                         @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        BatchFreightCalculationList batchFreightCalculationList = getBatchFreightCalculationList(xmlResponse);
        Geography geography = createGeography();
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("PC", "20");
        TMContainer tmContainer2 = new TMContainer("PC", "40");
        String isoCode1 = "4310";
        String isoCode2 = "4210";
        String containerRequest = "1x" + isoCode1 + ",1x" + isoCode2;
        String commodity = "GDSM";

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); returns(tmContainer1, tmContainer2);
            geographyClient.getLocationByUncode(anyString); result = geography; times = 2;
            networkParticipantClient.getByInttraCompanyId(anyInt); result = networkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean); result = subscription;
            tmClient.submitRequest((Subscription)any, anyString, (TMContainerDetail)any, (Geography)any, (Geography) any);
            result = batchFreightCalculationList;
            result = new WebApplicationException("Mock error", 500);
        }};

        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        try {
            contractRateService.getRates(1000, commodity, containerRequest, "CNDAL", "BEANR");
        } catch (WebApplicationException e) {
            String message = (e.getCause() == null) ? e.getMessage() : e.getCause().getMessage();
            System.out.println("Message = " + e.getMessage());
            System.out.println("Cause = " + e.getCause());
            assertEquals("Mock error", message);
            throw e;
        }
        fail("should have thrown an exception");
    }

    @Test(expected = WebApplicationException.class)
    public void testInvalidContainerInput(@Mocked GeographyClient geographyClient,
                                          @Mocked NetworkParticipantClient networkParticipantClient,
                                          @Mocked SubscriptionClient subscriptionClient,
                                          @Mocked TMClient tmClient,
                                          @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        TMContainer tmContainer1 = new TMContainer("PC", "20");
        String isoCode = "4310";
        String containerRequest = "1x" + isoCode + ",1x40XX";
        String commodity = "GDSM";

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); returns(tmContainer1,null);
        }};

        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        try {
            contractRateService.getRates(1000, commodity, containerRequest, "CNDAL", "BEANR");
        } catch (WebApplicationException e) {
            assertTrue(e.getMessage().contains("40XX"));
            throw e;
        }
        fail("should have thrown an exception");
    }

    @Test(expected = WebApplicationException.class)
    public void testInvalidQuantityInput(@Mocked GeographyClient geographyClient,
                                          @Mocked NetworkParticipantClient networkParticipantClient,
                                          @Mocked SubscriptionClient subscriptionClient,
                                          @Mocked TMClient tmClient,
                                          @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        String isoCode = "4310";
        String containerRequest = "100000x" + isoCode;
        String commodity = "GDSM";

        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        try {
            contractRateService.getRates(1000, commodity, containerRequest, "CNDAL", "BEANR");
        } catch (WebApplicationException e) {
            assertEquals(String.format("Quantity '%s' is invalid. Value should be a valid integer, up to 5 digits", "100000"), e.getMessage());
            throw e;
        }
        fail("should have thrown an exception");
    }

    @Test
    public void testLeadingSpacesKeyword(@Mocked GeographyClient geographyClient,
                                         @Mocked NetworkParticipantClient networkParticipantClient,
                                         @Mocked SubscriptionClient subscriptionClient,
                                         @Mocked TMClient tmClient,
                                         @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        BatchFreightCalculationList batchFreightCalculationList = getBatchFreightCalculationList(xmlResponse);
        Geography geography = createGeography();
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("20", "PC");
        String isoCode = "4310";
        String containerRequest = "1x" + isoCode;
        String commodity = "  GDSM";
        String keyword = "GDSM";

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); result = tmContainer1;
            geographyClient.getLocationByUncode(anyString); result = geography;
            networkParticipantClient.getByInttraCompanyId(anyInt); result = networkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean); result = subscription;
            tmClient.submitRequest(subscription, keyword, (TMContainerDetail)any, geography, geography); result = batchFreightCalculationList;
        }};
        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        List<ContractRate> result = contractRateService.getRates(1000, commodity, containerRequest, "CNDAL", "BEANR");

        // Verify post was executed.
        assertEquals(1, result.size());

    }

    @Test
    public void testNullKeyword(@Mocked GeographyClient geographyClient,
                                         @Mocked NetworkParticipantClient networkParticipantClient,
                                         @Mocked SubscriptionClient subscriptionClient,
                                         @Mocked TMClient tmClient,
                                         @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        BatchFreightCalculationList batchFreightCalculationList = getBatchFreightCalculationList(xmlResponse);
        Geography geography = createGeography();
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("20", "PC");
        String isoCode = "4310";
        String containerRequest = "1x" + isoCode;
        String commodity = null;
        String keyword = null;

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); result = tmContainer1;
            geographyClient.getLocationByUncode(anyString); result = geography;
            networkParticipantClient.getByInttraCompanyId(anyInt); result = networkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean); result = subscription;
            tmClient.submitRequest(subscription, keyword, (TMContainerDetail)any, geography, geography); result = batchFreightCalculationList;
        }};
        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        List<ContractRate> result = contractRateService.getRates(1000, commodity, containerRequest, "CNDAL", "BEANR");

        // Verify post was executed.
        assertEquals(1, result.size());

    }

    @Test
    public void testTwoKeywords(@Mocked GeographyClient geographyClient,
                                @Mocked NetworkParticipantClient networkParticipantClient,
                                @Mocked SubscriptionClient subscriptionClient,
                                @Mocked TMClient tmClient,
                                @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        BatchFreightCalculationList batchFreightCalculationList = getBatchFreightCalculationList(xmlResponse);
        Geography geography = createGeography();
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("20", "PC");
        String isoCode = "4310";
        String containerRequest = "1x" + isoCode;
        String commodity = "GDSM  HAPPY";
        String keyword = "GDSM";

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); result = tmContainer1;
            geographyClient.getLocationByUncode(anyString); result = geography;
            networkParticipantClient.getByInttraCompanyId(anyInt); result = networkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean); result = subscription;
            tmClient.submitRequest(subscription, keyword, (TMContainerDetail)any, geography, geography); result = batchFreightCalculationList;
        }};
        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        List<ContractRate> result = contractRateService.getRates(1000, commodity, containerRequest, "CNDAL", "BEANR");

        // Verify post was executed.
        assertEquals(1, result.size());

    }

    @Test
    public void testTwoKeywordsInvalid(@Mocked GeographyClient geographyClient,
                                       @Mocked NetworkParticipantClient networkParticipantClient,
                                       @Mocked SubscriptionClient subscriptionClient,
                                       @Mocked TMClient tmClient,
                                       @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        Geography geography = createGeography();
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("20", "PC");
        String isoCode = "4310";
        String containerRequest = "1x" + isoCode;
        String commodity = " HAPPY  GDSM";
        String keyword = "HAPPY";

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); result = tmContainer1;
            geographyClient.getLocationByUncode(anyString); result = geography;
            networkParticipantClient.getByInttraCompanyId(anyInt); result = networkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean); result = subscription;
            tmClient.submitRequest(subscription, keyword, (TMContainerDetail)any, geography, geography); result = null;
        }};
        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        List<ContractRate> result = contractRateService.getRates(1000, commodity, containerRequest, "CNDAL", "BEANR");
        assertEquals(0, result.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void missingResourceFile(@Mocked GeographyClient geographyClient,
                                    @Mocked NetworkParticipantClient networkParticipantClient,
                                    @Mocked SubscriptionClient subscriptionClient,
                                    @Mocked TMClient tmClient,
                                    @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        new MockUp<SharedUtil>() {
            @Mock
            String getResourceAsString(ClassLoader classLoader, String resource ) {
                throw new IllegalArgumentException("Mocked error");
            }
        };
        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyResourceFile(@Mocked GeographyClient geographyClient,
                                   @Mocked NetworkParticipantClient networkParticipantClient,
                                   @Mocked SubscriptionClient subscriptionClient,
                                   @Mocked TMClient tmClient,
                                   @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        new MockUp<SharedUtil>() {
            @Mock
            String getResourceAsString(ClassLoader classLoader, String resource ) {
                return "";
            }
        };
        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
    }

    @Test
    public void tooManyColumnsResourceFile(@Mocked GeographyClient geographyClient,
                                           @Mocked NetworkParticipantClient networkParticipantClient,
                                           @Mocked SubscriptionClient subscriptionClient,
                                           @Mocked TMClient tmClient,
                                           @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        BatchFreightCalculationList batchFreightCalculationList = getBatchFreightCalculationList(xmlResponse);
        Geography geography = createGeography();
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("PC", "20");
        String isoCode = "4310";
        String containerRequest = "1x" + isoCode + ",1x40XX";
        String commodity = "GDSM";
        new MockUp<SharedUtil>() {
            @Mock
            String getResourceAsString(ClassLoader classLoader, String resource ) {
                return "TM Carrier,INTTRA SCAC,Bad column";
            }
        };

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString);
            result = tmContainer1;
            geographyClient.getLocationByUncode(anyString);
            result = geography;
            networkParticipantClient.getByInttraCompanyId(anyInt);
            result = networkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean);
            result = subscription;
            tmClient.submitRequest((Subscription) any, anyString, (TMContainerDetail) any, (Geography) any, (Geography) any);
            result = batchFreightCalculationList;
        }};

        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        List<ContractRate> result = contractRateService.getRates(1000, commodity, containerRequest, "CNDAL", "BEANR");
        ContractRate contractRate = result.get(0);
        FreightCalculation rate = contractRate.getFreightCalculations().get(0);
        assertEquals("HAPAG LLOYD", rate.getCarrierScac());

    }

    @Test
    public void noMatchingCarrierResourceFile(@Mocked GeographyClient geographyClient,
                                              @Mocked NetworkParticipantClient networkParticipantClient,
                                              @Mocked SubscriptionClient subscriptionClient,
                                              @Mocked TMClient tmClient,
                                              @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        BatchFreightCalculationList batchFreightCalculationList = getBatchFreightCalculationList(xmlResponse);
        Geography geography = createGeography();
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("PC", "20");
        String isoCode = "4310";
        String containerRequest = "1x" + isoCode + ",1x40XX";
        String commodity = "GDSM";
        new MockUp<SharedUtil>() {
            @Mock
            String getResourceAsString(ClassLoader classLoader, String resource ) {
                return "TM Carrier,INTTRA SCAC";
            }
        };

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString);
            result = tmContainer1;
            geographyClient.getLocationByUncode(anyString);
            result = geography;
            networkParticipantClient.getByInttraCompanyId(anyInt);
            result = networkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean);
            result = subscription;
            tmClient.submitRequest((Subscription) any, anyString, (TMContainerDetail) any, (Geography) any, (Geography) any);
            result = batchFreightCalculationList;
        }};

        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        List<ContractRate> result = contractRateService.getRates(1000, commodity, containerRequest, "CNDAL", "BEANR");
        ContractRate contractRate = result.get(0);
        FreightCalculation rate = contractRate.getFreightCalculations().get(0);
        assertEquals("HAPAG LLOYD", rate.getCarrierScac());

    }

    @Test
    public void matchingCarrierResourceFile(@Mocked GeographyClient geographyClient,
                                            @Mocked NetworkParticipantClient networkParticipantClient,
                                            @Mocked SubscriptionClient subscriptionClient,
                                            @Mocked TMClient tmClient,
                                            @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        BatchFreightCalculationList batchFreightCalculationList = getBatchFreightCalculationList(xmlResponse);
        Geography geography = createGeography();
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("PC", "20");
        String isoCode = "4310";
        String containerRequest = "1x" + isoCode + ",1x40XX";
        String commodity = "GDSM";
        new MockUp<SharedUtil>() {
            @Mock
            String getResourceAsString(ClassLoader classLoader, String resource ) {
                return "HAPAG LLOYD, HLCU";
            }
        };

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString);
            result = tmContainer1;
            geographyClient.getLocationByUncode(anyString);
            result = geography;
            networkParticipantClient.getByInttraCompanyId(anyInt);
            result = networkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean);
            result = subscription;
            tmClient.submitRequest((Subscription) any, anyString, (TMContainerDetail) any, (Geography) any, (Geography) any);
            result = batchFreightCalculationList;
        }};

        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        List<ContractRate> result = contractRateService.getRates(1000, commodity, containerRequest, "CNDAL", "BEANR");
        ContractRate contractRate = result.get(0);
        FreightCalculation rate = contractRate.getFreightCalculations().get(0);
        assertEquals("HLCU", rate.getCarrierScac());
    }

    @Test
    public void caseinsentiveCarrierMatching(@Mocked GeographyClient geographyClient,
                                             @Mocked NetworkParticipantClient networkParticipantClient,
                                             @Mocked SubscriptionClient subscriptionClient,
                                             @Mocked TMClient tmClient,
                                             @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        BatchFreightCalculationList batchFreightCalculationList = getBatchFreightCalculationList(xmlResponse);
        Geography geography = createGeography();
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("PC", "20");
        String isoCode = "4310";
        String containerRequest = "1x" + isoCode + ",1x40XX";
        String commodity = "GDSM";
        new MockUp<SharedUtil>() {
            @Mock
            String getResourceAsString(ClassLoader classLoader, String resource ) {
                return "HaPaG LLOYD, HLcU";
            }
        };

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString);
            result = tmContainer1;
            geographyClient.getLocationByUncode(anyString);
            result = geography;
            networkParticipantClient.getByInttraCompanyId(anyInt);
            result = networkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean);
            result = subscription;
            tmClient.submitRequest((Subscription) any, anyString, (TMContainerDetail) any, (Geography) any, (Geography) any);
            result = batchFreightCalculationList;
        }};

        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        List<ContractRate> result = contractRateService.getRates(1000, commodity, containerRequest, "CNDAL", "BEANR");
        ContractRate contractRate = result.get(0);
        FreightCalculation rate = contractRate.getFreightCalculations().get(0);
        assertEquals("HLcU", rate.getCarrierScac());
    }

    @Test(expected = WebApplicationException.class)
    public void testInvalidLocation(@Mocked GeographyClient geographyClient,
                                    @Mocked NetworkParticipantClient networkParticipantClient,
                                    @Mocked SubscriptionClient subscriptionClient,
                                    @Mocked TMClient tmClient,
                                    @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        TMContainer tmContainer1 = new TMContainer("20", "PC");
        String isoCode = "4310";
        String containerRequest = "1x" + isoCode;
        String commodity = "GDSM";

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); result = tmContainer1;
            geographyClient.getLocationByUncode(anyString); result = null;
        }};
        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        contractRateService.getRates(1000, commodity, containerRequest, "CNDAL", "BEANR");

        // Verify request failed
        fail("Should have thrown an exception");
    }

    @Test(expected = WebApplicationException.class)
    public void testNoSubscription(@Mocked GeographyClient geographyClient,
                                   @Mocked NetworkParticipantClient networkParticipantClient,
                                   @Mocked SubscriptionClient subscriptionClient,
                                   @Mocked TMClient tmClient,
                                   @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        Geography geography = createGeography();
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("PC", "20");
        String isoCode = "4310";
        String containerRequest = "1x" + isoCode;
        String commodity = "GDSM";

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); result = tmContainer1;
            geographyClient.getLocationByUncode(anyString); result = geography;
            networkParticipantClient.getByInttraCompanyId(anyInt); result = networkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean); result = null;
        }};
        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        contractRateService.getRates(1000, commodity, containerRequest, "CNDAL", "BEANR");

        // Verify request failed
        fail("Should have thrown an exception");
    }

    @Test
    public void testHasParentSubscription(@Mocked GeographyClient geographyClient,
                                          @Mocked NetworkParticipantClient networkParticipantClient,
                                          @Mocked SubscriptionClient subscriptionClient,
                                          @Mocked TMClient tmClient,
                                          @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        BatchFreightCalculationList batchFreightCalculationList = getBatchFreightCalculationList(xmlResponse);
        Geography geography = createGeography();
        NetworkParticipant childNetworkParticipant = createNetworkParticipant();
        childNetworkParticipant.setGlobalParentId(2);
        NetworkParticipant parentNetworkParticipant = createNetworkParticipant();
        parentNetworkParticipant.setId(2);
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("PC", "20");
        String isoCode = "4310";
        String containerRequest = "1x" + isoCode;
        String commodity = "GDSM";

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); result = tmContainer1;
            geographyClient.getLocationByUncode(anyString); result = geography;
            networkParticipantClient.getByInttraCompanyId(anyInt); returns(childNetworkParticipant, parentNetworkParticipant);
            networkParticipantClient.getById(anyInt); result = parentNetworkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean); returns(null, subscription);
            tmClient.submitRequest(subscription, commodity, (TMContainerDetail)any, geography, geography); result = batchFreightCalculationList;
        }};
        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        List<ContractRate> result = contractRateService.getRates(1000, commodity, containerRequest, "CNDAL", "BEANR");
        assertEquals(1, result.size());
    }

    @Test(expected = WebApplicationException.class)
    public void testNoParentSubscription(@Mocked GeographyClient geographyClient,
                                         @Mocked NetworkParticipantClient networkParticipantClient,
                                         @Mocked SubscriptionClient subscriptionClient,
                                         @Mocked TMClient tmClient,
                                         @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        Geography geography = createGeography();
        NetworkParticipant childNetworkParticipant = createNetworkParticipant();
        childNetworkParticipant.setGlobalParentId(2);
        NetworkParticipant parentNetworkParticipant = createNetworkParticipant();
        parentNetworkParticipant.setId(2);
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("PC", "20");
        String isoCode = "4310";
        String containerRequest = "1x" + isoCode;
        String commodity = "GDSM";

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); result = tmContainer1;
            geographyClient.getLocationByUncode(anyString); result = geography;
            networkParticipantClient.getByInttraCompanyId(anyInt); returns(childNetworkParticipant, parentNetworkParticipant);
            networkParticipantClient.getById(anyInt); result = parentNetworkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean); result = null;
        }};
        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        contractRateService.getRates(1000, commodity, containerRequest, "CNDAL", "BEANR");

        // Verify request failed
        fail("Should have thrown an exception");
    }

    private Geography createGeography() {
        Geography geography = new Geography();
        geography.setUnLocode("ABCD");
        geography.setLocationName("ABCD");
        geography.setCountryName("ABCD");
        geography.setSubdivisionName("ABCD");
        return geography;
    }

    private NetworkParticipant createNetworkParticipant() {
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setInttraCompanyId(1000);
        networkParticipant.setId(1000);
        return networkParticipant;
    }

    private Subscription createSubscription() {
        Subscription subscription = new Subscription();
        Action action = new Action();
        action.setRefId("some.url.test");

        ActionParameter user = new ActionParameter();
        user.setActionParameterType(ActionParameterType.PARAMETER);
        user.setName(RatesParameters.tmUser.name());
        user.setValue("value");

        ActionParameter pwd = new ActionParameter();
        pwd.setActionParameterType(ActionParameterType.PARAMETER);
        pwd.setName(RatesParameters.tmPassword.name());
        pwd.setValue("value");

        action.setActionParameters(Arrays.asList(user,pwd));
        action.setSecure(true);
        action.setActionType(ActionType.WEBHOOK);

        subscription.setActions(Arrays.asList(action));
        return subscription;
    }

}