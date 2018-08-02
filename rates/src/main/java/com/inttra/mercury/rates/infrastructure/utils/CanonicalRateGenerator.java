package com.inttra.mercury.rates.infrastructure.utils;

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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class CanonicalRateGenerator {
    private final static Random rnd = new Random();
    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = UPPER.toLowerCase();
    private static final String DIGITS = "0123456789";
    private static final String alphanum = UPPER + LOWER + DIGITS;

    public static List<CanonicalRate> generateListOfRates(int n) {
        return Stream.generate(() -> CanonicalRateGenerator.generateRandomRate()).limit(n).collect(Collectors.toList());
    }

    public static CanonicalRate generateRandomRate() {
        CanonicalRate rate = new CanonicalRate();

        Charge aCharge1 = new Charge();
        aCharge1.setCode(randomString(UPPER, 3));
        aCharge1.setName(randomString(UPPER + LOWER, 10));
        aCharge1.setRateBasis(RateBasis.CONTAINER);
        aCharge1.setCost(new Money(328.0, Currency.USD));

        Charge aCharge2 = new Charge();
        aCharge2.setCode(randomString(UPPER, 3));
        aCharge2.setName(randomString(UPPER + LOWER, 10));
        aCharge2.setRateBasis(RateBasis.CONTAINER);
        aCharge2.setCost(new Money(70, Currency.USD));

        Charge aCharge3 = new Charge();
        aCharge3.setCode(randomString(UPPER, 3));
        aCharge3.setName(randomString(UPPER + LOWER, 10));
        aCharge3.setRateBasis(RateBasis.CONTAINER);
        aCharge3.setCost(new Money(70.0, Currency.USD));

        List<Charge> cList = new ArrayList<>();

        cList.add(aCharge1);
        cList.add(aCharge2);
        cList.add(aCharge3);

        rate.setCharges(cList);

        rate.setHashKey(UUID.randomUUID().toString());
        rate.setTransshipmentAllowed(false);
        rate.setCalculationType(CalculationType.FIXED);

        Carrier carrier = new Carrier();
        carrier.setScac(randomString(UPPER, 4));
        carrier.setName(randomString(UPPER + LOWER, 10));
        carrier.setInttraCompanyId(132);
        rate.setCarrier(carrier);

        RateOwner forwarder = new RateOwner();
        forwarder.setAlias(randomString(UPPER, 3));
        forwarder.setName(randomString(UPPER + LOWER, 10));
        forwarder.setInttraCompanyId(310);
        rate.setRateOwner(forwarder);

        ViewParty party1 = new ViewParty();
        party1.setAlias(randomString(UPPER, 4));

        ViewParty party2 = new ViewParty();
        party1.setAlias(randomString(UPPER, 4));

        List<ViewParty> parties = new ArrayList<>();
        parties.add(party1);
        parties.add(party2);
        rate.setPartiesWithViewRights(parties);

        rate.setComments(randomString(LOWER, 15));
        rate.setContainerType(randomString(UPPER, 4));
        rate.setContractNumber(randomString(UPPER + LOWER, 10));
        rate.setContractAmendmentVersion(randomString(DIGITS, 1));
        LocalDate fromDate = LocalDate.now().minusMonths(rnd.nextInt(5));
        LocalDate toDate = LocalDate.now().plusMonths(rnd.nextInt(5));
        rate.setEffectiveDate(fromDate);
        rate.setExpirationDate(toDate);


        List<String> commodityExclusions = Stream.generate(() -> randomString(alphanum, rnd.nextInt(10))).limit(4).collect(Collectors.toList());
        List<String> commodityInclusions = new ArrayList<>(Arrays.asList(randomString(UPPER, 3)));

        rate.setExcludedCommodities(commodityExclusions);
        rate.setIncludedCommodities(commodityInclusions);

        Location locationFrom = new Location();
        locationFrom.setUnloCode(randomString(UPPER, 5));

        Location locationTo = new Location();
        locationTo.setUnloCode(randomString(UPPER, 5));

        rate.setDestination(locationTo);
        rate.setPortOfDischarge(locationTo);
        rate.setPortOfLoad(locationFrom);
        rate.setOrigin(locationFrom);

        rate.setMoveType(MoveType.PORTTOPORT);
        rate.setTransitTimeInDays(21);
        rate.setTradeLaneName(randomString(UPPER, 5));
        rate.setServiceName(randomString(UPPER + DIGITS, 3));
        rate.setRateBasis(RateBasis.CONTAINER);

        return rate;
    }

    public static CanonicalRate generateStaticRate() {
        CanonicalRate rate = new CanonicalRate();

        Charge aCharge1 = new Charge();
        aCharge1.setCode("BAF");
        aCharge1.setName("Bunker Adjustment");
        aCharge1.setRateBasis(RateBasis.CONTAINER);
        aCharge1.setCost(new Money(328.0, Currency.USD));

        Charge aCharge2 = new Charge();
        aCharge2.setCode("CUC");
        aCharge2.setName("Chasis Charge");
        aCharge2.setRateBasis(RateBasis.CONTAINER);
        aCharge2.setCost(new Money(70, Currency.USD));

        Charge aCharge3 = new Charge();
        aCharge3.setCode("PSS");
        aCharge3.setName("Port Security Fee");
        aCharge3.setRateBasis(RateBasis.CONTAINER);
        aCharge3.setCost(new Money(70.0, Currency.USD));

        List<Charge> cList = rate.getCharges();

        cList.add(aCharge1);
        cList.add(aCharge2);
        cList.add(aCharge3);

        rate.setHashKey(UUID.randomUUID().toString());
        rate.setTransshipmentAllowed(false);
        aCharge1.setCost(new Money(3320.0, Currency.USD));
        rate.setCalculationType(CalculationType.FIXED);

        Carrier carrier = new Carrier();
        carrier.setScac("SUDU");
        carrier.setName("Hamburg Süd");
        carrier.setInttraCompanyId(132);
        rate.setCarrier(carrier);

        RateOwner forwarder = new RateOwner();
        forwarder.setAlias("ST1");
        forwarder.setName("Speedy and Timely");
        forwarder.setInttraCompanyId(310);
        rate.setRateOwner(forwarder);

        ViewParty party1 = new ViewParty();
        party1.setAlias("AAX1");

        ViewParty party2 = new ViewParty();
        party1.setAlias("BAX1");

        List<ViewParty> parties = new ArrayList<>();
        parties.add(party1);
        parties.add(party2);
        rate.setPartiesWithViewRights(parties);

        rate.setComments("Comments");
        rate.setContainerType("22G0");
        rate.setContractNumber("SUDU1234444");
        rate.setContractAmendmentVersion("1");
        LocalDate fromDate = LocalDate.now().minusMonths(5);
        LocalDate toDate = LocalDate.now().plusMonths(5);
        rate.setEffectiveDate(fromDate);
        rate.setExpirationDate(toDate);

        List<String> commodityExclusions = new ArrayList<>(Arrays.asList("temperature controlled cargo", "hazardous cargo", "cargo requiring special handling and/or equipment", "overweight containers"));
        List<String> commodityInclusions = new ArrayList<>(Arrays.asList("FAK"));

        rate.setExcludedCommodities(commodityExclusions);
        rate.setIncludedCommodities(commodityInclusions);

        Location locationFrom = new Location();
        locationFrom.setUnloCode("BEANR");

        Location locationTo = new Location();
        locationTo.setUnloCode("USNYC");

        rate.setDestination(locationTo);
        rate.setPortOfDischarge(locationTo);
        rate.setPortOfLoad(locationFrom);
        rate.setOrigin(locationFrom);

        rate.setMoveType(MoveType.PORTTOPORT);
        rate.setTransitTimeInDays(21);
        rate.setTradeLaneName("EU-NA");
        rate.setServiceName("AL1");
        rate.setRateBasis(RateBasis.CONTAINER);

        return rate;
    }

    private static String randomString(String type, int n) {
        char[] symbols = type.toCharArray();
        char[] buf = new char[n];
        for (int idx = 0; idx < buf.length; ++idx)
            buf[idx] = symbols[rnd.nextInt(symbols.length)];
        return new String(buf);
    }
}
