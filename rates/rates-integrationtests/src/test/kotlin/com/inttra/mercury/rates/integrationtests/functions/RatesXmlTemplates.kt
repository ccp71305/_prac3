package com.inttra.mercury.rates.integrationtests.functions

import com.inttra.atlantida.utils.TestUtil

object RatesXmlTemplates {

    fun createRates(from: String = "BEANR",
                    to: String = "USNYC",
                    portOfLoad: String = from,
                    portOfDischarge: String = to,
                    effectiveFrom: String = "2018-01-01",
                    effectiveUntil: String = "2018-12-31",
                    scacCode: String = "MSCU",
                    rateOwnerName: String = "INTTRA",
                    nacCustomerName: String = "Siemex Solutions HQ",
                    serviceName: String = "TA1",
                    tradeLane: String = "EU-NA",
                    transitTimeDays: Int = 21,
                    containerType: String = "22G0",
                    baseRate: Int = 2000,
                    baseCurrency: String = "USD",
                    chargeCost: Int = 320,
                    comments: String = "string",
                    commodityCategory: String = "FAK"): String {
        return """
        <Rates>
            <RateItem>
                <ContractNumber>12345</ContractNumber>
                <AmendmentVersion>2</AmendmentVersion>
                <EffectiveFrom>$effectiveFrom</EffectiveFrom>
                <EffectiveUntil>$effectiveUntil</EffectiveUntil>
                <Carrier>
                    <Scac>$scacCode</Scac>
                </Carrier>
                <RateOwner>
                    <Name>$rateOwnerName</Name>
                </RateOwner>
                <NACCustomer>
                    <Name>$nacCustomerName</Name>
                </NACCustomer>
                <ServiceName>$serviceName</ServiceName>
                <TradeLaneName>$tradeLane</TradeLaneName>
                <ServiceMode>PortToPort</ServiceMode>
                <LocationFrom>
                    <UNLOCODE>$from</UNLOCODE>
                </LocationFrom>
                <PortOfLoad>
                    <UNLOCODE>$portOfLoad</UNLOCODE>
                </PortOfLoad>
                <LocationTo>
                    <UNLOCODE>$to</UNLOCODE>
                </LocationTo>
                <PortOfDischarge>
                    <UNLOCODE>$portOfDischarge</UNLOCODE>
                </PortOfDischarge>
                <TransitTimeInDays>$transitTimeDays</TransitTimeInDays>
                <Charges>
                    <Item>
                        <Name>Base Ocean Freight</Name>
                        <Code>BAS</Code>
                        <Cost>$baseRate</Cost>
                        <RateBasis>PerContainer</RateBasis>
                        <IsIncluded>false</IsIncluded>
                        <IsApplicable>true</IsApplicable>
                        <CurrencyCode>$baseCurrency</CurrencyCode>
                    </Item>
                    <Item>
                        <Name>Bunker Charge</Name>
                        <Code>BUC</Code>
                        <Cost>$chargeCost</Cost>
                        <RateBasis>PerContainer</RateBasis>
                        <IsIncluded>false</IsIncluded>
                        <IsApplicable>true</IsApplicable>
                        <CurrencyCode>EUR</CurrencyCode>
                    </Item>
                </Charges>
                <ContainerType>$containerType</ContainerType>

                <CommodityCategory>
                    <CommodityCategoryKind>$commodityCategory</CommodityCategoryKind>
                    <IncludedCommodities>
                        <Commodity>Boats</Commodity>
                        <Commodity>Clay</Commodity>
                        <Commodity>Cotton</Commodity>
                    </IncludedCommodities>
                    <!--Optional:-->
                    <ExcludedCommodities>
                        <Commodity>Hazardous Fertilizers</Commodity>
                    </ExcludedCommodities>
                    <!--Optional:-->
                </CommodityCategory>

                <DangerousGoodsIndicator>false</DangerousGoodsIndicator>
                <ReeferDryUseIndicator>false</ReeferDryUseIndicator>
                <CalculationType>Fixed</CalculationType>
                <Comments>$comments</Comments>
            </RateItem>
        </Rates>
        """
    }

    fun createAddon(addonLocation: String = "BEANR",
                    portLocation: String = "USNYC",
                    effectiveFrom: String = "2018-01-01",
                    effectiveUntil: String = "2018-12-31",
                    cost: Int = 1000,
                    baseCurrency: String = "USD",
                    containerType: String = "22G0",
                    serviceMode: String = "Ramp",
                    transMode: String = "Rail",
                    tradeLane: String = "618",
                    serviceName: String = "PRX",
                    chargeName: String = "Congestion Fee Origin",
                    chargeCode: String = "CFO",
                    isIncluded: Boolean = true,
                    isApplicable: Boolean = false,
                    chargeRateBasis: String = "PerContainer",
                    chargeCost: Int = 320): String {
        return """
        <Addons>
            <AddonItem>
                <AmendmentVersion>2</AmendmentVersion>
                <AddOnLocation>
                    <UNLOCODE>$addonLocation</UNLOCODE>
                </AddOnLocation>
                <PortLocation>
                    <UNLOCODE>$portLocation</UNLOCODE>
                </PortLocation>
                <ContainerType>$containerType</ContainerType>
                <Cost>$cost</Cost>
                <Currency>$baseCurrency</Currency>
                <ServiceModeLocation>$serviceMode</ServiceModeLocation>
                <TransMode>$transMode</TransMode>
                <TradeLane>$tradeLane</TradeLane>
                <ServiceName>$serviceName</ServiceName>
                <Charges>
                    <Item>
                        <Name>$chargeName</Name>
                        <Code>$chargeCode</Code>
                        <Cost>$chargeCost</Cost>
                        <IsIncluded>$isIncluded</IsIncluded>
                        <IsApplicable>$isApplicable</IsApplicable>
                        <CurrencyCode>$baseCurrency</CurrencyCode>
                        <RateBasis>$chargeRateBasis</RateBasis>
                    </Item>
                </Charges>
                <EffectiveFrom>$effectiveFrom</EffectiveFrom>
                <EffectiveUntil>$effectiveUntil</EffectiveUntil>
            </AddonItem>
        </Addons>
        """
    }

    fun createConnectedRates(): String {
        return TestUtil.readFile("xml/templates/evergreen-ingestion-connected-rates.xml")
    }

    fun createConnectedAddons(): String {
        return TestUtil.readFile("xml/templates/evergreen-ingestion-connected-addons.xml")
    }

    fun createOceanFreightRate(): String {
        return TestUtil.readFile("xml/templates/evergreen-ingestion-per-ocean-freight-rate.xml")
    }
}
