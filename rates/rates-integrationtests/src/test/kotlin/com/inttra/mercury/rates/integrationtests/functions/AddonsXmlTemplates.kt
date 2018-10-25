package com.inttra.mercury.rates.integrationtests.functions

object AddonsXmlTemplates {

    fun createAddon(addonLocation: String = "AUFRE",
                    portLocation: String = "BEZEE",
                    effectiveFrom: String = "2018-01-01",
                    effectiveUntil: String = "2018-12-31",
                    serviceModeLocation: String = "Ramp",
                    transMode: String = "Rail",
                    tradeLane: String = "EU-NA",
                    containerType: String = "22G0",
                    baseRate: Int = 2000,
                    baseCurrency: String = "USD",
                    chargeCost: Int = 320): String {
        return """
        <Addons>
            <AddonItem>
                <AddOnLocation>
                  <UNLOCODE>$addonLocation</UNLOCODE>
                </AddOnLocation>
                <PortLocation>
                  <UNLOCODE>$portLocation</UNLOCODE>
                </PortLocation>
                <ContainerType>$containerType</ContainerType>
                <Cost>$baseRate</Cost>
                <Currency>$baseCurrency</Currency>
                <ServiceModeLocation>$serviceModeLocation</ServiceModeLocation>
                <TransMode>$transMode</TransMode>
                <TradeLane>$tradeLane-EU</TradeLane>
                <Charges>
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
                <EffectiveFrom>$effectiveFrom</EffectiveFrom>
                <EffectiveUntil>$effectiveUntil</EffectiveUntil>
            </AddonItem>
        </Addons>
        """
    }
}
