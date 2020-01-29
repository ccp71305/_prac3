package com.inttra.mercury.rates.contract.service;

import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.inttra.mercury.rates.contract.client.TMClient;
import com.inttra.mercury.rates.contract.model.tm.BatchFreightCalculationList;
import com.inttra.mercury.rates.contract.model.tm.TMContainer;
import com.inttra.mercury.rates.contract.model.tm.TMContainerDetail;
import com.inttra.mercury.rates.networkservices.geography.GeographyClient;
import com.inttra.mercury.rates.networkservices.geography.model.Geography;
import com.inttra.mercury.rates.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.rates.networkservices.subscription.SubscriptionClient;
import com.inttra.mercury.subscription.model.Action;
import com.inttra.mercury.subscription.model.ActionParameter;
import com.inttra.mercury.subscription.model.ActionParameterType;
import com.inttra.mercury.subscription.model.ActionType;
import com.inttra.mercury.subscription.model.RatesParameters;
import com.inttra.mercury.subscription.model.Subscription;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

public class ContractRateServiceTest {
    private final String xmlResponse = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
            "<BatchFreightCalculationList>" +
            "  <FreightCalculationList>" +
            "    <Reference_ID><![CDATA[1575480244]]></Reference_ID>" +
            "    <CreateDate>20191204</CreateDate>" +
            "    <UserOrganizationNum>666666</UserOrganizationNum>" +
            "    <UserOrganizationName>" +
            "      <![CDATA[MDISHIPPER]]>" +
            "    </UserOrganizationName>" +
            "    <UserId>REUIINTTRA</UserId>" +
            "    <QuoteNum>0</QuoteNum>" +
            "    <QuoteState></QuoteState>" +
            "    <CustomerName>" +
            "      <![CDATA[]]>" +
            "    </CustomerName>" +
            "    <Fax></Fax>" +
            "    <Phone></Phone>" +
            "    <E-mail>" +
            "      <![CDATA[]]>" +
            "    </E-mail>" +
            "    <ContactName>" +
            "      <![CDATA[]]>" +
            "    </ContactName>" +
            "    <ExpirationDate>0</ExpirationDate>" +
            "    <FreightCalculations>" +
            "      <FreightCalculation>" +
            "        <OrganizationNum>555555</OrganizationNum>" +
            "        <OrganizationName>TEST</OrganizationName>" +
            "        <TariffID>100</TariffID>" +
            "        <TariffType>CR</TariffType>" +
            "        <TariffCurrency>USD</TariffCurrency>" +
            "        <ContractName>CM121-ACA</ContractName>" +
            "        <AccessDate>20191204</AccessDate>" +
            "        <CommodityCategoryNum>110110</CommodityCategoryNum>" +
            "        <CommoditySequenceNum>0002</CommoditySequenceNum>" +
            "        <CommodityDescription>" +
            "          <![CDATA[GENERAL DEPARTMENT STORE MERCHANDISE]]>" +
            "        </CommodityDescription>" +
            "        <TLINum>0018</TLINum>" +
            "        <TLIEffectiveDate>20191101</TLIEffectiveDate>" +
            "        <TLIExpirationDate>20211031</TLIExpirationDate>" +
            "        <Count1>0</Count1>" +
            "        <CountUM>PCS</CountUM>" +
            "        <RatedCount>0</RatedCount>" +
            "        <RatedCountUM>PCS</RatedCountUM>" +
            "        <Height>0.00</Height>" +
            "        <HeightUM></HeightUM>" +
            "        <Length>0.00</Length>" +
            "        <LengthUM></LengthUM>" +
            "        <ThousandBoardFeet>0.000</ThousandBoardFeet>" +
            "        <RatedThousandBoard>0.000</RatedThousandBoard>" +
            "        <ActualValue>0.00</ActualValue>" +
            "        <RatedValue>0.00</RatedValue>" +
            "        <Volume>0.000</Volume>" +
            "        <VolumeUM>CBM</VolumeUM>" +
            "        <RatedVolume>0.000</RatedVolume>" +
            "        <RatedVolumeUM>CBM</RatedVolumeUM>" +
            "        <Weight>0.000</Weight>" +
            "        <WeightUM>KGS</WeightUM>" +
            "        <RatedWeight>0.000</RatedWeight>" +
            "        <RatedWeightUM>KGS</RatedWeightUM>" +
            "        <Width>0.00</Width>" +
            "        <WidthUM></WidthUM>" +
            "        <Count2>0</Count2>" +
            "        <ServiceType>YY</ServiceType>" +
            "        <ContainerSize>40</ContainerSize>" +
            "        <ContainerTemperatureCode></ContainerTemperatureCode>" +
            "        <ContainerType>PC</ContainerType>" +
            "        <PackagingType></PackagingType>" +
            "        <RateBasis>PC</RateBasis>" +
            "        <ShipperOwned>N</ShipperOwned>" +
            "        <StowageCode></StowageCode>" +
            "        <TransShip>N</TransShip>" +
            "        <StrippingMode>N/A</StrippingMode>" +
            "        <StuffingMode>N/A</StuffingMode>" +
            "        <HazardCode>N/A</HazardCode>" +
            "        <InlandDist>0.000</InlandDist>" +
            "        <OriginInlandDist>0.000</OriginInlandDist>" +
            "        <DestinationInlandDist>0.000</DestinationInlandDist>" +
            "        <OriginInlandMode>N/A</OriginInlandMode>" +
            "        <DestinationInlandMode>N/A</DestinationInlandMode>" +
            "        <CarrierCode></CarrierCode>" +
            "        <FreightForwarderCode>N/A</FreightForwarderCode>" +
            "        <Origin>DALIAN</Origin>" +
            "        <OriginCode>020823</OriginCode>" +
            "        <OriginType>P</OriginType>" +
            "        <OriginState></OriginState>" +
            "        <OriginStateCode></OriginStateCode>" +
            "        <OriginZip></OriginZip>" +
            "        <OriginCountry>CHINA</OriginCountry>" +
            "        <OriginVia></OriginVia>" +
            "        <OriginViaCode></OriginViaCode>" +
            "        <OriginViaState></OriginViaState>" +
            "        <OriginViaStateCode></OriginViaStateCode>" +
            "        <OriginViaZip></OriginViaZip>" +
            "        <OriginViaCountry></OriginViaCountry>" +
            "        <Destination>ANTWERPEN</Destination>" +
            "        <DestinationCode>008817</DestinationCode>" +
            "        <DestinationType>P</DestinationType>" +
            "        <DestinationState></DestinationState>" +
            "        <DestinationStateCode></DestinationStateCode>" +
            "        <DestinationZip></DestinationZip>" +
            "        <DestinationCountry>BELGIUM</DestinationCountry>" +
            "        <DestinationVia></DestinationVia>" +
            "        <DestinationViaCode></DestinationViaCode>" +
            "        <DestinationViaState></DestinationViaState>" +
            "        <DestinationViaStateCode></DestinationViaStateCode>" +
            "        <DestinationViaZip></DestinationViaZip>" +
            "        <DestinationViaCountry></DestinationViaCountry>" +
            "        <Incoterm></Incoterm>" +
            "        <RateType>S</RateType>" +
            "        <Carrier>CMACGM</Carrier>" +
            "        <TransitTime>0</TransitTime>" +
            "        <LineCode></LineCode>" +
            "        <TransitTimeLocationCode></TransitTimeLocationCode>" +
            "        <VesselName></VesselName>" +
            "        <VoyageNumber></VoyageNumber>" +
            "        <DepartureDate>0</DepartureDate>" +
            "        <ArrivalDate>0</ArrivalDate>" +
            "        <WeightOrMeasure></WeightOrMeasure>" +
            "        <NumberOfContainers>1</NumberOfContainers>" +
            "        <TLIRate>2200.00</TLIRate>" +
            "        <TLIRateCurrency>USD</TLIRateCurrency>" +
            "        <ModifiedBOF></ModifiedBOF>" +
            "        <BOFPaymentTerm></BOFPaymentTerm>" +
            "        <BOFInTariffCurrency>2200.00</BOFInTariffCurrency>" +
            "        <AdjustedBOFInTariffCurrency>0.00</AdjustedBOFInTariffCurrency>" +
            "        <BOFAlternateCurrencyCode></BOFAlternateCurrencyCode>" +
            "        <BOFInAlternateCurrency>0.00</BOFInAlternateCurrency>" +
            "        <AdjustedBOFInAlternateCurrency>0.00</AdjustedBOFInAlternateCurrency>" +
            "        <Total>2526.72</Total>" +
            "        <PrepaidTotal>0.00</PrepaidTotal>" +
            "        <CollectTotal>0.00</CollectTotal>" +
            "        <AdjustedTotal>0.00</AdjustedTotal>" +
            "        <AdjustedPrepaidTotal>0.00</AdjustedPrepaidTotal>" +
            "        <AdjustedCollectTotal>0.00</AdjustedCollectTotal>" +
            "        <MarkupDescription></MarkupDescription>" +
            "        <ChangedLocation></ChangedLocation>" +
            "        <ChangedServiceCode></ChangedServiceCode>" +
            "        <ChangedCommodity></ChangedCommodity>" +
            "        <FlexAV1></FlexAV1>" +
            "        <CalculationErrors>" +
            "          <CalculationError>" +
            "            <Error>" +
            "              <![CDATA[No payment profile was found.]]>" +
            "            </Error>" +
            "          </CalculationError>" +
            "        </CalculationErrors>" +
            "        <Rules>" +
            "          <Rule>" +
            "            <OrganizationNum>555555</OrganizationNum>" +
            "            <OrganizationName>" +
            "              <![CDATA[TEST]]>" +
            "            </OrganizationName>" +
            "            <TariffID>100</TariffID>" +
            "            <RuleNum>010</RuleNum>" +
            "            <SubRule>D</SubRule>" +
            "            <RuleTitle>" +
            "              <![CDATA[ODF - Origin Documentation Fee]]>" +
            "            </RuleTitle>" +
            "            <SpecialChargeID>000000000</SpecialChargeID>" +
            "            <ConditionNum>2</ConditionNum>" +
            "            <CycleNum>32</CycleNum>" +
            "            <EffectiveDate>20191101</EffectiveDate>" +
            "            <TariffCurrencyCode>USD</TariffCurrencyCode>" +
            "            <ChargeAmountInTariffCurrency>106.70</ChargeAmountInTariffCurrency>" +
            "            <AdjustedChargeAmountInTariffCurrency>0.00</AdjustedChargeAmountInTariffCurrency>" +
            "            <AlternateCurrencyCode>CNY</AlternateCurrencyCode>" +
            "            <ChargeAmountInAlternateCurrency>750.00</ChargeAmountInAlternateCurrency>" +
            "            <AdjustedChargeAmountInAlternateCurrency>0.00</AdjustedChargeAmountInAlternateCurrency>" +
            "            <AddedToTotal>Y</AddedToTotal>" +
            "            <ChargePaymentTerm></ChargePaymentTerm>" +
            "            <UserDefinedCharge></UserDefinedCharge>" +
            "            <ModifiedCharge></ModifiedCharge>" +
            "          </Rule>" +
            "          <Rule>" +
            "            <OrganizationNum>555555</OrganizationNum>" +
            "            <OrganizationName>" +
            "              <![CDATA[TEST]]>" +
            "            </OrganizationName>" +
            "            <TariffID>100</TariffID>" +
            "            <RuleNum>023</RuleNum>" +
            "            <SubRule>A</SubRule>" +
            "            <RuleTitle>" +
            "              <![CDATA[OTHC - Origin Terminal Handling]]>" +
            "            </RuleTitle>" +
            "            <SpecialChargeID>000000000</SpecialChargeID>" +
            "            <ConditionNum>2</ConditionNum>" +
            "            <CycleNum>40</CycleNum>" +
            "            <EffectiveDate>20191101</EffectiveDate>" +
            "            <TariffCurrencyCode>USD</TariffCurrencyCode>" +
            "            <ChargeAmountInTariffCurrency>158.62</ChargeAmountInTariffCurrency>" +
            "            <AdjustedChargeAmountInTariffCurrency>0.00</AdjustedChargeAmountInTariffCurrency>" +
            "            <AlternateCurrencyCode>CNY</AlternateCurrencyCode>" +
            "            <ChargeAmountInAlternateCurrency>1115.00</ChargeAmountInAlternateCurrency>" +
            "            <AdjustedChargeAmountInAlternateCurrency>0.00</AdjustedChargeAmountInAlternateCurrency>" +
            "            <AddedToTotal>Y</AddedToTotal>" +
            "            <ChargePaymentTerm></ChargePaymentTerm>" +
            "            <UserDefinedCharge></UserDefinedCharge>" +
            "            <ModifiedCharge></ModifiedCharge>" +
            "          </Rule>" +
            "          <Rule>" +
            "            <OrganizationNum>555555</OrganizationNum>" +
            "            <OrganizationName>" +
            "              <![CDATA[TEST]]>" +
            "            </OrganizationName>" +
            "            <TariffID>100</TariffID>" +
            "            <RuleNum>023</RuleNum>" +
            "            <SubRule>B</SubRule>" +
            "            <RuleTitle>" +
            "              <![CDATA[DTHC - Destination Terminal Handline]]>" +
            "            </RuleTitle>" +
            "            <SpecialChargeID>000000000</SpecialChargeID>" +
            "            <ConditionNum>2</ConditionNum>" +
            "            <CycleNum>45</CycleNum>" +
            "            <EffectiveDate>20191101</EffectiveDate>" +
            "            <TariffCurrencyCode>USD</TariffCurrencyCode>" +
            "            <ChargeAmountInTariffCurrency>61.40</ChargeAmountInTariffCurrency>" +
            "            <AdjustedChargeAmountInTariffCurrency>0.00</AdjustedChargeAmountInTariffCurrency>" +
            "            <AlternateCurrencyCode>EUR</AlternateCurrencyCode>" +
            "            <ChargeAmountInAlternateCurrency>55.00</ChargeAmountInAlternateCurrency>" +
            "            <AdjustedChargeAmountInAlternateCurrency>0.00</AdjustedChargeAmountInAlternateCurrency>" +
            "            <AddedToTotal>Y</AddedToTotal>" +
            "            <ChargePaymentTerm></ChargePaymentTerm>" +
            "            <UserDefinedCharge></UserDefinedCharge>" +
            "            <ModifiedCharge></ModifiedCharge>" +
            "          </Rule>" +
            "        </Rules>" +
            "        <SpecialCharges></SpecialCharges>" +
            "      </FreightCalculation>" +
            "    </FreightCalculations>" +
            "  </FreightCalculationList>" +
            "</BatchFreightCalculationList>";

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
    private BatchFreightCalculationList batchFreightCalculationList;

    @Before
    public void setup() throws Exception {
        final XmlMapper XML_MAPPER = new XmlMapper();
        XML_MAPPER.setPropertyNamingStrategy(PropertyNamingStrategy.UPPER_CAMEL_CASE);
        JavaTimeModule timeModule = new JavaTimeModule();
        timeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(DateTimeFormatter.ofPattern("yyyyMMdd")));
        timeModule.addSerializer(LocalDate.class, new LocalDateSerializer(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        XML_MAPPER.registerModule(timeModule);
        XML_MAPPER.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        batchFreightCalculationList = XML_MAPPER.readValue(xmlResponse, BatchFreightCalculationList.class);
    }

    @Test
    public void testMultipleCalls(@Mocked GeographyClient geographyClient,
                                  @Mocked NetworkParticipantClient networkParticipantClient,
                                  @Mocked SubscriptionClient subscriptionClient,
                                  @Mocked TMClient tmClient,
                                  @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        Geography geography = createGeography();
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("PC", "20");
        TMContainer tmContainer2 = new TMContainer("PC", "40");

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); returns(tmContainer1, tmContainer2);
            geographyClient.getLocationByUncode(anyString); result = geography;
            networkParticipantClient.getByInttraCompanyId(anyInt); result = networkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean); result = subscription;
            tmClient.submitRequest((Subscription)any, anyString, (TMContainerDetail)any, (Geography)any, (Geography) any); result = batchFreightCalculationList;
        }};

        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        List<BatchFreightCalculationList> result = contractRateService.getRates(1000, "GDSM", "1x40PC,1x40XX", "CNDAL", "BEANR");

        // two results, same response
        assertEquals(2, result.size());

        // Validate response
        BatchFreightCalculationList batchFreightCalculationList = result.get(0);
        // Integer Conversion
        assertEquals(Integer.valueOf(20191204), batchFreightCalculationList.getFreightCalculationList().getCreateDate());

        // Array Conversion
        assertEquals(3, batchFreightCalculationList.getFreightCalculationList().getFreightCalculations().getFreightCalculation().get(0).getRules().getRule().size());

        //Float Conversion
        assertEquals(Float.valueOf(106.70f), batchFreightCalculationList.getFreightCalculationList().getFreightCalculations().getFreightCalculation().get(0).getRules().getRule().get(0).getChargeAmountInTariffCurrency());

        //String with CData conversion
        assertEquals("1575480244", batchFreightCalculationList.getFreightCalculationList().getReferenceId());

        //String without CData conversion
        assertEquals("CM121-ACA", batchFreightCalculationList.getFreightCalculationList().getFreightCalculations().getFreightCalculation().get(0).getContractName());

        //Null data
        assertNull(batchFreightCalculationList.getFreightCalculationList().getFreightCalculations().getFreightCalculation().get(0).getSpecialCharges());

    }

    @Test(expected = WebApplicationException.class)
    public void testMultipleCallsOneFail(@Mocked GeographyClient geographyClient,
                                         @Mocked NetworkParticipantClient networkParticipantClient,
                                         @Mocked SubscriptionClient subscriptionClient,
                                         @Mocked TMClient tmClient,
                                         @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        Geography geography = createGeography();
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("PC", "20");
        TMContainer tmContainer2 = new TMContainer("PC", "40");

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); returns(tmContainer1, tmContainer2);
            geographyClient.getLocationByUncode(anyString); result = geography; times = 2;
            networkParticipantClient.getByInttraCompanyId(anyInt); result = networkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean); result = subscription;
            tmClient.submitRequest((Subscription)any, anyString, (TMContainerDetail)any, (Geography)any, (Geography) any); result = batchFreightCalculationList;
            tmClient.submitRequest((Subscription)any, anyString, (TMContainerDetail)any, (Geography)any, (Geography) any); result = new WebApplicationException("Mock error", 500);
        }};

        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        try {
            contractRateService.getRates(1000, "GDSM", "1x40PC,1x40XX", "CNDAL", "BEANR");
        } catch (WebApplicationException e) {
            assertEquals("Mock error", e.getMessage());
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

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); result = tmContainer1;
        }};

        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        try {
            contractRateService.getRates(1000, "GDSM", "1x40PC,1X40XX", "CNDAL", "BEANR");
        } catch (WebApplicationException e) {
            assertEquals(String.format("Could not parse '%s' into quantity and ISO Container Code", "1X40XX"), e.getMessage());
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
        TMContainer tmContainer1 = new TMContainer("PC", "20");

        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        try {
            contractRateService.getRates(1000, "GDSM", "100000x40PC", "CNDAL", "BEANR");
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
        Geography geography = createGeography();
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("20", "PC");
        TMContainerDetail tmContainerDetail = new TMContainerDetail(1, "PC", "20");
        String commodity = "  GDSM";
        String keyword = "GDSM";

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); result = tmContainer1;
            geographyClient.getLocationByUncode(anyString); result = geography;
            networkParticipantClient.getByInttraCompanyId(anyInt); result = networkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean); result = subscription;
            tmClient.submitRequest(subscription, keyword, tmContainerDetail, geography, geography); result = batchFreightCalculationList;
        }};
        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        List<BatchFreightCalculationList> result = contractRateService.getRates(1000, commodity, "1x4310", "CNDAL", "BEANR");

        // Verify post was executed.
        assertEquals(1, result.size());

    }

    @Test
    public void testNullKeyword(@Mocked GeographyClient geographyClient,
                                         @Mocked NetworkParticipantClient networkParticipantClient,
                                         @Mocked SubscriptionClient subscriptionClient,
                                         @Mocked TMClient tmClient,
                                         @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        Geography geography = createGeography();
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("20", "PC");
        TMContainerDetail tmContainerDetail = new TMContainerDetail(1, "PC", "20");
        String commodity = null;
        String keyword = null;

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); result = tmContainer1;
            geographyClient.getLocationByUncode(anyString); result = geography;
            networkParticipantClient.getByInttraCompanyId(anyInt); result = networkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean); result = subscription;
            tmClient.submitRequest(subscription, keyword, tmContainerDetail, geography, geography); result = batchFreightCalculationList;
        }};
        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        List<BatchFreightCalculationList> result = contractRateService.getRates(1000, commodity, "1x4310", "CNDAL", "BEANR");

        // Verify post was executed.
        assertEquals(1, result.size());

    }

    @Test
    public void testTwoKeywords(@Mocked GeographyClient geographyClient,
                                @Mocked NetworkParticipantClient networkParticipantClient,
                                @Mocked SubscriptionClient subscriptionClient,
                                @Mocked TMClient tmClient,
                                @Mocked ISOContainerToTmContainer isoContainerToTmContainer) {
        Geography geography = createGeography();
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Subscription subscription = createSubscription();
        TMContainer tmContainer1 = new TMContainer("20", "PC");
        TMContainerDetail tmContainerDetail = new TMContainerDetail(1, "PC", "20");
        String commodity = "GDSM  HAPPY";
        String keyword = "GDSM";

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); result = tmContainer1;
            geographyClient.getLocationByUncode(anyString); result = geography;
            networkParticipantClient.getByInttraCompanyId(anyInt); result = networkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean); result = subscription;
            tmClient.submitRequest(subscription, keyword, tmContainerDetail, geography, geography); result = batchFreightCalculationList;
        }};
        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        List<BatchFreightCalculationList> result = contractRateService.getRates(1000, commodity, "1x4310", "CNDAL", "BEANR");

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
        TMContainerDetail tmContainerDetail = new TMContainerDetail(1, "PC", "20");
        String commodity = " HAPPY  GDSM";
        String keyword = "HAPPY";

        new Expectations() {{
            isoContainerToTmContainer.getTMContainerFromIsoContainerCode(anyString); result = tmContainer1;
            geographyClient.getLocationByUncode(anyString); result = geography;
            networkParticipantClient.getByInttraCompanyId(anyInt); result = networkParticipant;
            subscriptionClient.getSubscriptionByInttraCompanyIdAndActiveStatus(anyInt, anyBoolean); result = subscription;
            tmClient.submitRequest(subscription, keyword, tmContainerDetail, geography, geography); result = null;
        }};
        ContractRateService contractRateService = new ContractRateService(geographyClient, networkParticipantClient, subscriptionClient, tmClient, isoContainerToTmContainer);
        List<BatchFreightCalculationList> result = contractRateService.getRates(1000, commodity, "1x4310", "CNDAL", "BEANR");
        assertEquals(0, result.size());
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