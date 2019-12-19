package com.inttra.mercury.rates.contract.client;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.inttra.mercury.rates.common.ExternalClient;
import com.inttra.mercury.rates.contract.model.BatchFreightCalculationList;
import com.inttra.mercury.rates.contract.model.TMContainerDetail;
import com.inttra.mercury.rates.networkservices.geography.model.Geography;
import com.inttra.mercury.subscription.model.Action;
import com.inttra.mercury.subscription.model.ActionParameter;
import com.inttra.mercury.subscription.model.ActionParameterType;
import com.inttra.mercury.subscription.model.ActionType;
import com.inttra.mercury.subscription.model.RatesParameters;
import com.inttra.mercury.subscription.model.Subscription;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

public class TMClientTest {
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

    private final String badRequestResponse = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<BatchFreightCalculationList>\n" +
            "\t<RequestFreightCalculationFailed>\n" +
            "\t\t<ValidationErrors>\n" +
            "\t\t\t<ValidationError>\n" +
            "\t\t\t\t<ParameterName>CommodityNumber</ParameterName>\n" +
            "\t\t\t\t<Error>Specify either commodity keyword or commodity number</Error>\n" +
            "\t\t\t</ValidationError>\n" +
            "\t\t</ValidationErrors>\n" +
            "\t\t<SearchError></SearchError>\n" +
            "\t\t<RequestFreightCalculation>\n" +
            "\t\t\t<UserId>REUIINTTRA</UserId>\n" +
            "\t\t\t<Password>IN2OPAP</Password>\n" +
            "\t\t\t<AccessDate>20191204</AccessDate>\n" +
            "\t\t\t<Reference_ID>1575480244</Reference_ID>\n" +
            "\t\t\t<ContractName></ContractName>\n" +
            "\t\t\t<CommodityKeyword1></CommodityKeyword1>\n" +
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
            "\t\t\t<LineCodeKeyword3>test</LineCodeKeyword3>\n" +
            "\t\t\t<Incoterm></Incoterm>\n" +
            "\t\t\t<RateType></RateType>\n" +
            "\t\t\t<TLINum></TLINum>\n" +
            "\t\t</RequestFreightCalculation>\n" +
            "\t</RequestFreightCalculationFailed>\n" +
            "</BatchFreightCalculationList>";

    private final String badSchemaResponse = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<Parsing_SchemaValidation_Failure>\n" +
            "\t<Errors>\n" +
            "\t\t<Error>\n" +
            "\t\t\t<![CDATA[cvc-complex-type.2.4.a: Invalid content was found starting with element 'userId'. One of '{UserId}' is expected.]]>\n" +
            "\t\t</Error>\n" +
            "\t</Errors>\n" +
            "</Parsing_SchemaValidation_Failure>";

    private final String noDataResponse = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<BatchFreightCalculationList>\n" +
            "<RequestFreightCalculationFailed>\n" +
            "<ValidationErrors></ValidationErrors>\n" +
            "<SearchError>No rate was found</SearchError>\n" +
            "<RequestFreightCalculation>\n" +
            "<UserId>REUIINTTRA</UserId>\n" +
            "<Password>IN2OPAP</Password>\n" +
            "<AccessDate>20191204</AccessDate>\n" +
            "<Reference_ID>1575480244</Reference_ID>\n" +
            "<ContractName></ContractName>\n" +
            "<CommodityKeyword1>GDSMX</CommodityKeyword1>\n" +
            "<LogicalConnection1></LogicalConnection1>\n" +
            "<CommodityKeyword2></CommodityKeyword2>\n" +
            "<LogicalConnection2></LogicalConnection2>\n" +
            "<CommodityKeyword3></CommodityKeyword3>\n" +
            "<ContainerSize>40</ContainerSize>\n" +
            "<ContainerType>PC</ContainerType>\n" +
            "<ContainerISO></ContainerISO>\n" +
            "<NumberOfContainers>1</NumberOfContainers>\n" +
            "<RateBasis></RateBasis>\n" +
            "<ServiceType></ServiceType>\n" +
            "<ContainerTemperatureCode></ContainerTemperatureCode>\n" +
            "<PackagingType></PackagingType>\n" +
            "<StrippingMode></StrippingMode>\n" +
            "<StuffingMode></StuffingMode>\n" +
            "<StowageCode></StowageCode>\n" +
            "<FreightForwarderCode></FreightForwarderCode>\n" +
            "<HazardCode></HazardCode>\n" +
            "<TransShip></TransShip>\n" +
            "<ShipperOwned></ShipperOwned>\n" +
            "<CarrierCode></CarrierCode>\n" +
            "<ActualMBF></ActualMBF>\n" +
            "<ActualValue></ActualValue>\n" +
            "<Length></Length>\n" +
            "<LengthUM></LengthUM>\n" +
            "<Width></Width>\n" +
            "<WidthUM></WidthUM>\n" +
            "<Height></Height>\n" +
            "<HeightUM></HeightUM>\n" +
            "<Volume></Volume>\n" +
            "<VolumeUM></VolumeUM>\n" +
            "<Weight></Weight>\n" +
            "<WeightUM></WeightUM>\n" +
            "<PieceCount></PieceCount>\n" +
            "<PieceCountUM></PieceCountUM>\n" +
            "<OriginInlandMode></OriginInlandMode>\n" +
            "<DestinationInlandMode></DestinationInlandMode>\n" +
            "<OriginType>P</OriginType>\n" +
            "<Origin>Dalian</Origin>\n" +
            "<OriginCountry>CHINA</OriginCountry>\n" +
            "<OriginStateCode></OriginStateCode>\n" +
            "<OriginZip></OriginZip>\n" +
            "<OriginVia></OriginVia>\n" +
            "<OriginViaCountry></OriginViaCountry>\n" +
            "<OriginViaStateCode></OriginViaStateCode>\n" +
            "<DestinationType>P</DestinationType>\n" +
            "<Destination>Antwerpen</Destination>\n" +
            "<DestinationCountry>BELGIUM</DestinationCountry>\n" +
            "<DestinationStateCode></DestinationStateCode>\n" +
            "<DestinationZip></DestinationZip>\n" +
            "<DestinationVia></DestinationVia>\n" +
            "<DestinationViaCountry></DestinationViaCountry>\n" +
            "<DestinationViaStateCode></DestinationViaStateCode>\n" +
            "<OrgorScac>this is some data</OrgorScac>\n" +
            "<TariffNumber></TariffNumber>\n" +
            "<CommodityNumber></CommodityNumber>\n" +
            "<LineCodeKeyword1>no data here</LineCodeKeyword1>\n" +
            "<LineCodeLogicalConnection1></LineCodeLogicalConnection1>\n" +
            "<LineCodeKeyword2></LineCodeKeyword2>\n" +
            "<LineCodeLogicalConnection2></LineCodeLogicalConnection2>\n" +
            "<LineCodeKeyword3></LineCodeKeyword3>\n" +
            "<Incoterm></Incoterm>\n" +
            "<RateType></RateType>\n" +
            "<TLINum></TLINum>\n" +
            "</RequestFreightCalculation>\n" +
            "</RequestFreightCalculationFailed>\n" +
            "</BatchFreightCalculationList>";

    @Mocked
    org.slf4j.LoggerFactory loggerFactory;

    @Mocked
    org.slf4j.Logger logger;

    @Test
    public void convertValidResponse() {
        final XmlMapper XML_MAPPER = new XmlMapper();
        XML_MAPPER.setPropertyNamingStrategy(PropertyNamingStrategy.UPPER_CAMEL_CASE);
        JavaTimeModule timeModule = new JavaTimeModule();
        timeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(DateTimeFormatter.ofPattern("yyyyMMdd")));
        timeModule.addSerializer(LocalDate.class, new LocalDateSerializer(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        XML_MAPPER.registerModule(timeModule);
        XML_MAPPER.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        try {
            BatchFreightCalculationList batchFreightCalculationList = XML_MAPPER.readValue(xmlResponse, BatchFreightCalculationList.class);
            assertNotNull(batchFreightCalculationList);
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

        } catch (IOException e) {
            e.printStackTrace();
            fail("Could not convert payload");
        }
    }

    @Test
    public void convertNoDataResponse() {
        final XmlMapper XML_MAPPER = new XmlMapper();
        XML_MAPPER.setPropertyNamingStrategy(PropertyNamingStrategy.UPPER_CAMEL_CASE);
        JavaTimeModule timeModule = new JavaTimeModule();
        timeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(DateTimeFormatter.ofPattern("yyyyMMdd")));
        timeModule.addSerializer(LocalDate.class, new LocalDateSerializer(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        XML_MAPPER.registerModule(timeModule);
        XML_MAPPER.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        try {
            BatchFreightCalculationList batchFreightCalculationList = XML_MAPPER.readValue(noDataResponse, BatchFreightCalculationList.class);
            assertNotNull(batchFreightCalculationList);
            assertNotNull(batchFreightCalculationList.getRequestFreightCalculationFailed());
            assertNull(batchFreightCalculationList.getRequestFreightCalculationFailed().getValidationErrors());
            assertEquals("No rate was found", batchFreightCalculationList.getRequestFreightCalculationFailed().getSearchError());
            assertNotNull(batchFreightCalculationList.getRequestFreightCalculationFailed().getRequestFreightCalculation());
            assertEquals("this is some data", batchFreightCalculationList.getRequestFreightCalculationFailed().getRequestFreightCalculation().getOrgorScac());
            assertEquals("no data here", batchFreightCalculationList.getRequestFreightCalculationFailed().getRequestFreightCalculation().getLineCodeKeyword1());

        } catch (IOException e) {
            e.printStackTrace();
            fail("Could not convert payload");
        }
    }

    @Test
    public void convertInValidRequestResponse() {
        final XmlMapper XML_MAPPER = new XmlMapper();
        XML_MAPPER.setPropertyNamingStrategy(PropertyNamingStrategy.UPPER_CAMEL_CASE);
        JavaTimeModule timeModule = new JavaTimeModule();
        timeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(DateTimeFormatter.ofPattern("yyyyMMdd")));
        timeModule.addSerializer(LocalDate.class, new LocalDateSerializer(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        XML_MAPPER.registerModule(timeModule);
        XML_MAPPER.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        final ObjectMapper mapper = new ObjectMapper();
        try {
            BatchFreightCalculationList batchFreightCalculationList = XML_MAPPER.readValue(badRequestResponse, BatchFreightCalculationList.class);

            assertNotNull(batchFreightCalculationList);
            assertNotNull(batchFreightCalculationList.getRequestFreightCalculationFailed());
            assertEquals("", batchFreightCalculationList.getRequestFreightCalculationFailed().getSearchError());
            assertNotNull(batchFreightCalculationList.getRequestFreightCalculationFailed().getValidationErrors());
            assertNotNull(batchFreightCalculationList.getRequestFreightCalculationFailed().getValidationErrors().getValidationError());
            assertEquals("CommodityNumber", batchFreightCalculationList.getRequestFreightCalculationFailed().getValidationErrors().getValidationError().get(0).getParameterName());
            assertEquals("Specify either commodity keyword or commodity number", batchFreightCalculationList.getRequestFreightCalculationFailed().getValidationErrors().getValidationError().get(0).getError());
            assertEquals("test", batchFreightCalculationList.getRequestFreightCalculationFailed().getRequestFreightCalculation().getLineCodeKeyword3());

        } catch (IOException e) {
            e.printStackTrace();
            fail("Could not convert payload");
        }
    }

    @Test
    public void validResponse(@Mocked ExternalClient externalClient) {
        new Expectations() {{
            externalClient.post(anyString, (MultivaluedMap)any, (MultivaluedMap)any, anyInt, (GenericType) any); result = xmlResponse;
        }};
        Subscription subscription = createSubscription();
        String commodity = "commodity";
        TMContainerDetail tmContainerDetail = new TMContainerDetail(1,"PC", "20");
        Geography origin = createGeography();
        Geography destination = createGeography();

        TMClient tmClient = new TMClient(externalClient);
        BatchFreightCalculationList batchFreightCalculationList = tmClient.submitRequest(subscription, commodity, tmContainerDetail, origin, destination);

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

    @Test
    public void nullCommodity(@Mocked ExternalClient externalClient) {
        new Expectations() {{
            externalClient.post(anyString, (MultivaluedMap)any, (MultivaluedMap)any, anyInt, (GenericType) any); result = xmlResponse;
        }};
        Subscription subscription = createSubscription();
        TMContainerDetail tmContainerDetail = new TMContainerDetail(1,"PC", "20");
        Geography origin = createGeography();
        Geography destination = createGeography();

        TMClient tmClient = new TMClient(externalClient);
        BatchFreightCalculationList batchFreightCalculationList = tmClient.submitRequest(subscription, null, tmContainerDetail, origin, destination);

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

    @Test
    public void testBadRequestResponse(@Mocked ExternalClient externalClient) {
        new Expectations() {{
            externalClient.post(anyString, (MultivaluedMap)any, (MultivaluedMap)any, anyInt, (GenericType) any); result = badRequestResponse;
        }};
        Subscription subscription = createSubscription();
        String commodity = "commodity";
        TMContainerDetail tmContainerDetail = new TMContainerDetail(1,"PC", "20");
        Geography origin = createGeography();
        Geography destination = createGeography();

        TMClient tmClient = new TMClient(externalClient);
        try {
            tmClient.submitRequest(subscription, commodity, tmContainerDetail, origin, destination);
        } catch (WebApplicationException e) {
            assertEquals(badRequestResponse,  e.getCause().getMessage());
        }
        new Verifications() {{
            logger.error(anyString, anyString);
        }};

    }

    @Test
    public void testBadSchemaResponse(@Mocked ExternalClient externalClient) {
        new Expectations() {{
            externalClient.post(anyString, (MultivaluedMap)any, (MultivaluedMap)any, anyInt, (GenericType) any); result = badSchemaResponse;
        }};
        Subscription subscription = createSubscription();
        String commodity = "commodity";
        TMContainerDetail tmContainerDetail = new TMContainerDetail(1,"PC", "20");
        Geography origin = createGeography();
        Geography destination = createGeography();

        TMClient tmClient = new TMClient(externalClient);
        try {
            tmClient.submitRequest(subscription, commodity, tmContainerDetail, origin, destination);
        } catch (WebApplicationException e) {
            assertEquals(badSchemaResponse,  e.getCause().getMessage());
        }
        new Verifications() {{
            logger.error(anyString, anyString);
        }};

    }

    @Test
    public void testFailedConnection(@Mocked ExternalClient externalClient) {
        new Expectations() {{
            externalClient.post(anyString, (MultivaluedMap)any, (MultivaluedMap)any, anyInt, (GenericType) any); result = new SocketTimeoutException("Mocked Error");
        }};
        Subscription subscription = createSubscription();
        String commodity = "commodity";
        TMContainerDetail tmContainerDetail = new TMContainerDetail(1,"PC", "20");
        Geography origin = createGeography();
        Geography destination = createGeography();

        TMClient tmClient = new TMClient(externalClient);
        try {
            tmClient.submitRequest(subscription, commodity, tmContainerDetail, origin, destination);
        } catch (WebApplicationException e) {
            assertEquals("Mocked Error",  e.getCause().getMessage());
        }
    }

    @Test
    public void testNoResultsResponse(@Mocked ExternalClient externalClient) {
        new Expectations() {{
            externalClient.post(anyString, (MultivaluedMap)any, (MultivaluedMap)any, anyInt, (GenericType) any); result = noDataResponse;
        }};
        Subscription subscription = createSubscription();
        String commodity = "commodity";
        TMContainerDetail tmContainerDetail = new TMContainerDetail(1,"PC", "20");
        Geography origin = createGeography();
        Geography destination = createGeography();

        TMClient tmClient = new TMClient(externalClient);
        BatchFreightCalculationList batchFreightCalculationList = tmClient.submitRequest(subscription, commodity, tmContainerDetail, origin, destination);
        assertNull(batchFreightCalculationList);

    }

    private Geography createGeography() {
        Geography geography = new Geography();
        geography.setUnLocode("ABCD");
        geography.setLocationName("ABCD");
        geography.setCountryName("ABCD");
        geography.setSubdivisionName("ABCD");
        return geography;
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