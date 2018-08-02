package com.inttra.mercury.rates.application;

import com.inttra.mercury.rates.domain.model.CalculationType;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.domain.model.Carrier;
import com.inttra.mercury.rates.domain.model.Charge;
import com.inttra.mercury.rates.domain.model.Currency;
import com.inttra.mercury.rates.domain.model.Location;
import com.inttra.mercury.rates.domain.model.Money;
import com.inttra.mercury.rates.domain.model.MoveType;
import com.inttra.mercury.rates.domain.model.RateBasis;
import com.inttra.mercury.rates.domain.model.RateOwner;
import com.inttra.mercury.rates.domain.model.ViewParty;
import com.inttra.mercury.rates.infrastructure.GeographyClient;
import com.inttra.mercury.rates.infrastructure.RateRepository;
import com.inttra.mercury.rates.infrastructure.external.Geography;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;


@Singleton
@Slf4j
public class RateApplicationService {
    private final RateRepository rateRepository;
    private final GeographyClient geographyClient;

    @Inject
    public RateApplicationService(RateRepository rateRepository, GeographyClient geographyClient) {
        this.rateRepository = rateRepository;
        this.geographyClient = geographyClient;
    }

    public CanonicalRate saveRate(CanonicalRate rate) {
        return rateRepository.save(rate);
    }

    public List<CanonicalRate> saveRates(List<CanonicalRate> rates) {
        Set<String> cachedPorts = new HashSet<>();

        List<CanonicalRate> filteredRates = rates.stream().filter(rate -> checkAndLogLocation(cachedPorts, rate)).collect(Collectors.toList());

        return rateRepository.saveAll(filteredRates);
    }

    private boolean checkAndLogLocation(Set<String> cache, CanonicalRate rate) {
        boolean correctUnloCodes = checkAndCache(cache, rate.getPortOfDischarge().getUnloCode())
                && checkAndCache(cache, rate.getPortOfLoad().getUnloCode())
                && checkAndCache(cache, rate.getDestination().getUnloCode())
                && checkAndCache(cache, rate.getOrigin().getUnloCode());

        if (!correctUnloCodes) {
            log.error("Rate with contract number {} has non matched UNLOCODE and will be ignored", rate.getContractNumber());
        }

        return correctUnloCodes;
    }

    private boolean checkAndCache(Set<String> cache, String destinationCode) {
        if (cache.contains(destinationCode)) {
            return true;
        }

        Optional<Geography> geography = geographyClient.getByUnlocCode(destinationCode);
        if (geography.isPresent()) {
            cache.add(geography.get().getUnLocode());
            return true;
        }

        return false;
    }

    public List<CanonicalRate> getbyPOLandPOD(String POL, String POD){
        return rateRepository.ratesByPortPair(POL,POD);
    }

    public List<CanonicalRate> getAllRates(){

        List<CanonicalRate> ratesList = new ArrayList<>();

        CanonicalRate aRate1 = new CanonicalRate();

        Charge aCharge1 = new Charge();
        aCharge1.setCode("BAF");
        aCharge1.setName("Bunker Adjustment");
        aCharge1.setRateBasis(RateBasis.CONTAINER);
        aCharge1.setCost(new Money(328.0, Currency.USD));

        Charge aCharge2= new Charge();
        aCharge2.setCode("CUC");
        aCharge2.setName("Chasis Charge");
        aCharge2.setRateBasis(RateBasis.CONTAINER);
        aCharge1.setCost(new Money(70, Currency.USD));

        Charge aCharge3= new Charge();
        aCharge3.setCode("PSS");
        aCharge3.setName("Port Security Fee");
        aCharge3.setRateBasis(RateBasis.CONTAINER);
        aCharge1.setCost(new Money(70.0, Currency.USD));

        List<Charge> cList = aRate1.getCharges();

        cList.add(aCharge1);
        cList.add(aCharge2);
        cList.add(aCharge3);

        aRate1.setHashKey(UUID.randomUUID().toString());
        aRate1.setTransshipmentAllowed(false);
        aCharge1.setCost(new Money(3320.0, Currency.USD));
        aRate1.setCalculationType(CalculationType.FIXED);

        Carrier carrier = new Carrier();
        carrier.setScac("SUDU");
        carrier.setName("Hamburg Süd");
        carrier.setInttraCompanyId(132);
        aRate1.setCarrier(carrier);

        RateOwner forwarder = new RateOwner();
        forwarder.setAlias("ST1");
        forwarder.setName("Speedy and Timely");
        forwarder.setInttraCompanyId(310);
        aRate1.setRateOwner(forwarder);

        ViewParty party1 = new ViewParty();
        party1.setAlias("AAX1");

        ViewParty party2 = new ViewParty();
        party1.setAlias("BAX1");


        List<ViewParty> parties =  new ArrayList<>();
        parties.add(party1);
        parties.add(party2);
        aRate1.setPartiesWithViewRights(parties);


        aRate1.setComments("Comments");
        aRate1.setContainerType("22G0");
        aRate1.setContractNumber("SUDU1234444");
        aRate1.setContractAmendmentVersion("1");
        LocalDate fromDate = LocalDate.now().minusMonths(5);
        LocalDate toDate = LocalDate.now().plusMonths(5);
        aRate1.setEffectiveDate(fromDate);
        aRate1.setExpirationDate(toDate);

        List<String> commodityExclusions =  new ArrayList<>(Arrays.asList("temperature controlled cargo", "hazardous cargo", "cargo requiring special handling and/or equipment", "overweight containers"));
        List<String> commodityInclusions =  new ArrayList<>(Arrays.asList("FAK"));

        Location locationFrom = new Location();
        locationFrom.setUnloCode("BEANR");



        Location locationTo = new Location();
        locationTo.setUnloCode("USNYC");

        aRate1.setDestination(locationTo);
        aRate1.setPortOfDischarge(locationTo);
        aRate1.setPortOfLoad(locationFrom);
        aRate1.setOrigin(locationFrom);

        aRate1.setMoveType(MoveType.PORTTOPORT);
        aRate1.setTransitTimeInDays(21);
        aRate1.setTradeLaneName("EU-NA");
        aRate1.setServiceName("AL1");
        aRate1.setRateBasis(RateBasis.CONTAINER);

        ratesList.add(aRate1);

        return ratesList;

    }
}
