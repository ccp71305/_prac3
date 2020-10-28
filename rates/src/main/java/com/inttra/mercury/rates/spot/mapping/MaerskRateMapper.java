package com.inttra.mercury.rates.spot.mapping;

import com.google.inject.Inject;
import com.inttra.mercury.rates.spot.clients.maersk.MaerskTermsAndConditionsClient;
import com.inttra.mercury.rates.spot.model.canonical.ChargeType;
import com.inttra.mercury.rates.spot.model.canonical.DetentionAndDemurrage;
import com.inttra.mercury.rates.spot.model.canonical.Penalties;
import com.inttra.mercury.rates.spot.model.canonical.Price;
import com.inttra.mercury.rates.spot.model.canonical.PriceLineItem;
import com.inttra.mercury.rates.spot.model.canonical.Schedule;
import com.inttra.mercury.rates.spot.model.canonical.ScheduleDetail;
import com.inttra.mercury.rates.spot.model.canonical.ScheduleRate;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;
import com.inttra.mercury.rates.spot.model.maersk.ImportDnDConditions;
import com.inttra.mercury.rates.spot.model.maersk.Offer;
import com.inttra.mercury.rates.spot.model.maersk.Offers;
import com.inttra.mercury.rates.spot.model.maersk.PenaltyFees;
import com.inttra.mercury.rates.spot.model.maersk.Price_Per_Container;
import com.inttra.mercury.rates.spot.model.maersk.RouteScheduleFull;
import com.inttra.mercury.rates.spot.model.maersk.RouteSchedulesWithPrice;
import com.inttra.mercury.rates.spot.model.maersk.Surcharge_Per_Container;
import com.inttra.mercury.rates.spot.model.maersk.Surcharge_Per_Doc;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
public class MaerskRateMapper {
    private static final int MINUTES_IN_A_DAY = 1440;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final MaerskTermsAndConditionsClient termsAndConditionsClient;

    @Inject
    public MaerskRateMapper(MaerskTermsAndConditionsClient termsAndConditionsClient) {
        this.termsAndConditionsClient = termsAndConditionsClient;
    }

    public SpotRates map(Offers offers, String preferredLanguage) {
        if (offers == null || offers.getOffers() == null || offers.getOffers().isEmpty() || offers.getOffers().get(0) == null) {
            return null;
        }

        Offer offer = offers.getOffers().get(0);
        List<ScheduleRate> scheduleRates = new ArrayList<>();
        ScheduleRate scheduleRate;

        for (RouteSchedulesWithPrice routeSchedulesWithPrice : offer.getRouteSchedulesWithPrices()) {
            // Filter out all Spot rates where fmcRegulationApplies = true
            if (!routeSchedulesWithPrice.getRouteScheduleFull().isFmcRegulationApplies()) {
                scheduleRate = new ScheduleRate();
                scheduleRate.setSchedule(mapRouteSchedule(routeSchedulesWithPrice.getRouteScheduleFull()));
                scheduleRate.setPrices(mapPrices(routeSchedulesWithPrice.getPrice()));
                scheduleRate.setTotalPriceUSD(routeSchedulesWithPrice.getPrice().getTotal());
                scheduleRate.setTotalBaseOceanFreightPriceUSD(routeSchedulesWithPrice.getPrice().getTotalbas());
                scheduleRate.setRollable(routeSchedulesWithPrice.isRollableOptionEnabled());
                scheduleRate.setDetentionAndDemurrageList(mapDemurrageAndDetention(routeSchedulesWithPrice.getImportDnDConditions()));
                scheduleRate.setPenaltiesList(mapPenalties(routeSchedulesWithPrice.getPenaltyFees()));
                scheduleRates.add(scheduleRate);
            }
        }

        return SpotRates.builder()
                .spotRateId(UUID.randomUUID().toString())
                .carrierScac(offer.getProductOffer().getBrandScac())
                .originUnloc(offer.getProductOffer().getOriginUnLocCode())
                .originDisplayName(offer.getProductOffer().getOriginDisplayName())
                .destinationUnloc(offer.getProductOffer().getDestinationUnLocCode())
                .destinationDisplayName(offer.getProductOffer().getDestinationDisplayName())
                .validFromDate(parseDate(offer.getProductOffer().getValidFromDate(), "Valid From Date"))
                .validToDate(parseDate(offer.getProductOffer().getValidToDate(), "Valid To Date"))
                .scheduleRates(scheduleRates)
                .termsAndConditionsUrl(termsAndConditionsClient.getLanguageSpecificUrl(preferredLanguage))
                .build();
    }

    private Schedule mapRouteSchedule(RouteScheduleFull routeScheduleFull) {
        //Map Schedule
        Schedule canonicalSchedule = new Schedule();
        ScheduleDetail canonicalScheduleDetail = null;
        canonicalSchedule.setFromLocation(routeScheduleFull.getFromLocation().getSiteName());
        canonicalSchedule.setToLocation(routeScheduleFull.getToLocation().getSiteName());
        canonicalSchedule.setDepartureDate(routeScheduleFull.getFromLocation().getDate()
                .concat("T")
                .concat(routeScheduleFull.getFromLocation().getTime()));
        canonicalSchedule.setArrivalDate(routeScheduleFull.getToLocation().getDate()
                .concat("T")
                .concat(routeScheduleFull.getToLocation().getTime()));

        canonicalSchedule.setVessel(routeScheduleFull.getVessel().getName());
        canonicalSchedule.setVoyageNumber(routeScheduleFull.getVoyageNumber());
        try {
            canonicalSchedule.setTransitTimeInDays(Double.parseDouble(routeScheduleFull.getTransitTime()) / MINUTES_IN_A_DAY);
        } catch (NumberFormatException ex) {
            log.warn("Error in Converting Transit Time ({}) into Days: ", routeScheduleFull.getTransitTime(), ex);
            canonicalSchedule.setTransitTimeInDays(0);
        }

        List<ScheduleDetail> canonicalScheduleDetailList = new ArrayList<>();
        for (com.inttra.mercury.rates.spot.model.maersk.ScheduleDetail detail : routeScheduleFull.getScheduleDetails()) {
            canonicalScheduleDetail = new ScheduleDetail();
            canonicalScheduleDetail.setFromLocation(detail.getFromLocation().getSiteName());
            canonicalScheduleDetail.setToLocation(detail.getToLocation().getSiteName());
            canonicalScheduleDetail.setVessel(detail.getTransport().getVessel().getName());
            canonicalScheduleDetail.setVoyageNumber(detail.getTransport().getVoyageNumber());
            canonicalScheduleDetailList.add(canonicalScheduleDetail);
        }
        canonicalSchedule.setScheduleDetails(canonicalScheduleDetailList);
        return canonicalSchedule;
    }

    private List<Price> mapPrices(com.inttra.mercury.rates.spot.model.maersk.Price maerskPrice) {
        List<Price> canonicalPriceList = new ArrayList<>();
        List<PriceLineItem> docSurchargeCanonicalPriceLineItemList = new ArrayList<>();

        // Doc Surcharges
        if (maerskPrice.getSurcharges_per_doc() != null && maerskPrice.getSurcharges_per_doc().size() > 0) {
            for (Surcharge_Per_Doc surchargePerDoc : maerskPrice.getSurcharges_per_doc()) {
                docSurchargeCanonicalPriceLineItemList.add(mapPriceLineItem(surchargePerDoc.getChargedescription()
                        , ChargeType.SURCHARGE_PER_DOC.toString()
                        , surchargePerDoc.getCurrency()
                        , surchargePerDoc.getRatetype()
                        , (int) surchargePerDoc.getQty()
                        , surchargePerDoc.getAmount()
                        , surchargePerDoc.getAmountusd()
                        , surchargePerDoc.getRate()
                        , surchargePerDoc.getRateusd()));
            }
        }

        Price canonicalPrice;
        for (Price_Per_Container pricePerContainer : maerskPrice.getPrices_per_container()) {
            canonicalPrice = new Price();
            canonicalPrice.setPriceId(pricePerContainer.getPriceid());
            canonicalPrice.setContainerType(pricePerContainer.getContainersizetype());
            canonicalPrice.setPriceValidFromDate(parseDate(pricePerContainer.getPriceValidFromDate(), "Price Valid From Date"));
            List<PriceLineItem> canonicalPriceLineItemList = new ArrayList<>(docSurchargeCanonicalPriceLineItemList);

            //add Bas
            canonicalPriceLineItemList.add(mapPriceLineItem(pricePerContainer.getBas().getChargedescription()
                    , ChargeType.BASE_OCEAN_PRICE.toString()
                    , pricePerContainer.getBas().getCurrency()
                    , pricePerContainer.getBas().getRatetype()
                    , (int) pricePerContainer.getBas().getQty()
                    , pricePerContainer.getBas().getAmount()
                    , pricePerContainer.getBas().getAmountusd()
                    , pricePerContainer.getBas().getRate()
                    , pricePerContainer.getBas().getRateusd()));

            //add surcharges
            if (pricePerContainer.getSurcharges_per_container() != null) {
                for (Surcharge_Per_Container surchargepercontainer : pricePerContainer.getSurcharges_per_container()) {

                    canonicalPriceLineItemList.add(mapPriceLineItem(surchargepercontainer.getChargedescription()
                            , ChargeType.SURCHARGE_PER_CONTAINER.toString()
                            , surchargepercontainer.getCurrency()
                            , surchargepercontainer.getRatetype()
                            , (int) surchargepercontainer.getQty()
                            , surchargepercontainer.getAmount()
                            , surchargepercontainer.getAmountusd()
                            , surchargepercontainer.getRate()
                            , surchargepercontainer.getRateusd()));

                }
            }

            canonicalPrice.setPriceLineItems(canonicalPriceLineItemList);
            canonicalPrice.setTotalBaseOceanFreightPriceUSD(maerskPrice.getTotalbas());
            canonicalPrice.setTotalPriceUSD(maerskPrice.getTotal());
            canonicalPriceList.add(canonicalPrice);

        }
        return canonicalPriceList;

    }

    private PriceLineItem mapPriceLineItem(String chargeDescription,
                                           String chargeType,
                                           String currency,
                                           String rateType,
                                           int quantity,
                                           double amount,
                                           double amountUsd,
                                           double rate,
                                           double rateUsd) {

        PriceLineItem priceLineItem = new PriceLineItem();
        priceLineItem.setChargeName(chargeDescription);
        priceLineItem.setChargeType(chargeType);
        priceLineItem.setOriginCurrency(currency);
        priceLineItem.setRateType(rateType);
        priceLineItem.setQuantity(quantity);
        priceLineItem.setTotalAmount(amount);
        priceLineItem.setTotalAmountInUSD(amountUsd);
        priceLineItem.setUnitRate(rate);
        priceLineItem.setUnitRateInUSD(rateUsd);

        return priceLineItem;
    }

    private List<DetentionAndDemurrage> mapDemurrageAndDetention(List<ImportDnDConditions> importDnDConditionsList){
        List<DetentionAndDemurrage> mapResult = new ArrayList<>();
        if(importDnDConditionsList != null && importDnDConditionsList.size() > 0){
            mapResult = importDnDConditionsList.stream()
               .map(mapper -> DetentionAndDemurrageMapper.MAPPER.toDetentionAndDemurrage(mapper))
               .collect(Collectors.toList());
        }
        return mapResult;
    }
    
    private List<Penalties> mapPenalties(List<PenaltyFees> penaltyFeesList){
        List<Penalties> mapResult = new ArrayList<>();
        if(penaltyFeesList != null && penaltyFeesList.size() > 0){
            mapResult = penaltyFeesList.stream()
                .map(mapper -> PenaltyMapper.MAPPER.mapToPenalties(mapper))
                .collect(Collectors.toList());
        }
        return mapResult;
    }
    
    private Date parseDate(String dateValue, String dateField) {
        try {
            if (StringUtils.isNotBlank(dateValue)) {
                return java.sql.Date.valueOf(LocalDate.parse(dateValue, DATE_FORMATTER));
            }
        } catch (DateTimeParseException ex) {
            log.warn("Could not parse {}, date value {}" , dateField, dateValue, ex);
        }
        return null;
    }

}
