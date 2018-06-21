package com.inttra.mercury.rates.services;

import com.inttra.mercury.rates.model.*;
import com.inttra.mercury.rates.peristence.RatesDao;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;


@Singleton
@Slf4j
public class RatesService {

    private RatesDao ratesDao;

    @Inject
    public RatesService(RatesDao ratesDao){
        this.ratesDao = ratesDao;
    }

    public Rate saveRate(Rate rate)
    {
        Rate aRate = ratesDao.save(rate);
        return aRate;
    }

    public List<Rate> getbyPOLandPOD(String POL, String POD){
        return ratesDao.findManyByPortPair(POL,POD);
    }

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

        aRate1.setHashKey(UUID.randomUUID().toString());
        aRate1.setTransshipmentAllowed(false);
        aRate1.setBaseRate(3320.0);
        aRate1.setBaseRateCurrency(CurrencyCodeType.USD);
        aRate1.setCalculationType(CalculationType.FIXED);

        NetworkParticipant carrier = new NetworkParticipant();
        carrier.setScac("SUDU");
        carrier.setName("Hamburg Süd");
        carrier.setInttraCompanyId(132);
        aRate1.setCarrier(carrier);

        NetworkParticipant forwarder = new NetworkParticipant();
        forwarder.setAlias("ST1");
        forwarder.setName("Speedy and Timely");
        forwarder.setInttraCompanyId(310);
        aRate1.setRateOwner(forwarder);

        NetworkParticipant party1 = new NetworkParticipant();
        party1.setAlias("AAX1");

        NetworkParticipant party2 = new NetworkParticipant();
        party1.setAlias("BAX1");


        List<NetworkParticipant> parties =  new ArrayList<>();
        parties.add(party1);
        parties.add(party2);
        aRate1.setPartiesWithViewRights(parties);


        aRate1.setComments("Comments");
        aRate1.setContainerType("22G0");
        aRate1.setContractNumber("SUDU1234444");
        aRate1.setContractAmendmentVersion("1");
        LocalDate fromDate = LocalDate.now().minusMonths(5);
        LocalDate toDate = LocalDate.now().plusMonths(5);
        aRate1.setEffectiveFrom(fromDate);
        aRate1.setEffectiveUntil(toDate);

        List<String> commodityExclusions =  new ArrayList<>(Arrays.asList("temperature controlled cargo", "hazardous cargo", "cargo requiring special handling and/or equipment", "overweight containers"));
        List<String> commodityInclusions =  new ArrayList<>(Arrays.asList("FAK"));

        Location locationFrom = new Location();
        locationFrom.setUnloCode("BEANR");



        Location locationTo = new Location();
        locationTo.setUnloCode("USNYC");

        aRate1.setLocationTo(locationTo);
        aRate1.setPortOfDischarge(locationTo);
        aRate1.setPortOfLoad(locationFrom);
        aRate1.setLocationFrom(locationFrom);

        aRate1.setServiceMode(MoveType.PORTTOPORT);
        aRate1.setTransitTimeInDays(21);
        aRate1.setTradeLaneName("EU-NA");
        aRate1.setServiceName("AL1");
        aRate1.setRateBasis(RateBasisType.CONTAINER);

        ratesList.add(aRate1);

        return ratesList;

    }
}
