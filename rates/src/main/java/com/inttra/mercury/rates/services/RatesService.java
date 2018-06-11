package com.inttra.mercury.rates.services;

import com.inttra.mercury.rates.model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class RatesService {

    public List<Rate> getAllRates(){

        List<Rate> ratesList = new ArrayList<>();

        Rate aRate1 = new Rate();

        Charge aCharge1 = new Charge();
        aCharge1.setCode("BAF");
        aCharge1.setName("Bunker Adjustment");
        aCharge1.setCost(328.0);
        aCharge1.setCurrencyCode(CurrencyCodeType.USD);

        Charge aCharge2= new Charge();
        aCharge2.setCode("CUC");
        aCharge2.setName("Chasis Charge");
        aCharge2.setCost(70.0);
        aCharge2.setCurrencyCode(CurrencyCodeType.USD);

        Charge aCharge3= new Charge();
        aCharge3.setCode("PSS");
        aCharge3.setName("Port Security Fee");
        aCharge3.setCost(70.0);
        aCharge3.setCurrencyCode(CurrencyCodeType.USD);

        List<Charge> cList = aRate1.getCharges();

        cList.add(aCharge1);
        cList.add(aCharge2);
        cList.add(aCharge3);

        aRate1.setUniqueId(UUID.randomUUID().toString());
        aRate1.setAreTransshipmentsAllowed(false);
        aRate1.setBaseRate(3320.0);
        aRate1.setCurrencyCode(CurrencyCodeType.USD);
        aRate1.setCalculationType(CalculationType.FIXED);
        aRate1.setCarrierName("Hamburg Süd");
        aRate1.setScac("SUDU");
        aRate1.setCarrierParticipantId(132);
        aRate1.setNetworkParticipantAlias("ST1");
        aRate1.setNetworkParticipantName("Speedy and Timely");
        aRate1.setComments("Comments");
        aRate1.setContainerTypeCode("22G0");
        aRate1.setContractNumber("SUDU1234444");
        aRate1.setContractAmendmentVersion("1");
        LocalDate fromDate = LocalDate.now().minusMonths(5);
        LocalDate toDate = LocalDate.now().plusMonths(5);
        aRate1.setEffectiveFrom(fromDate);
        aRate1.setEffectiveUntil(toDate);

        List<String> commodityExclusions =  new ArrayList<>(Arrays.asList("temperature controlled cargo", "hazardous cargo", "cargo requiring special handling and/or equipment", "overweight containers"));
        aRate1.setExcludedCommodityTypeNames(commodityExclusions);
        aRate1.setFreightType("FAK");
        List<String> commodityInclusions =  new ArrayList<>(Arrays.asList("FAK"));
        aRate1.setIncludedCommodityTypeNames(commodityInclusions);

        Location locationFrom = new Location();
        locationFrom.setUnlocCode("BEANR");

        Location locationTo = new Location();
        locationTo.setUnlocCode("USNYC");

        aRate1.setLocationTo(locationTo);
        aRate1.setLocationFrom(locationFrom);

        aRate1.setServiceMode(MoveType.PORTTOPORT);
        aRate1.setTransitTimeInDays(21);
        aRate1.setTradeLaneName("EU-NA");
        aRate1.setTariffCategory(TariffCategoryType.MARITIME);
        aRate1.setServiceName("AL1");
        aRate1.setRateBasis(RateBasisType.CONTAINER);
        List<String> parties =  new ArrayList<>(Arrays.asList("AA1X", "BAAC"));
        aRate1.setPartiesWithViewRights(parties);

        ratesList.add(aRate1);

        return ratesList;

    }
}
