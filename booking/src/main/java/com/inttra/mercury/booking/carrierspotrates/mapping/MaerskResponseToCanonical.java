package com.inttra.mercury.booking.carrierspotrates.mapping;

import com.inttra.mercury.booking.carrierspotrates.model.canonical.ChargeType;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.PriceLineItem;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.Schedule;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.ScheduleRate;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Offer;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Offers;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Price_Per_Container;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.RouteScheduleFull;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.RouteSchedulesWithPrice;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Surcharge_Per_Container;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Surcharge_Per_Doc;
import lombok.extern.slf4j.Slf4j;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
public class MaerskResponseToCanonical {
    SimpleDateFormat formatDate = new SimpleDateFormat("yyyy-MM-dd");

    public SpotRates map(Offers carrierResponse) {

        Offer offer = carrierResponse.getOffers().get(0);

        List<ScheduleRate> scheduleRates = new ArrayList<>();
        ScheduleRate scheduleRate;

        for (RouteSchedulesWithPrice routeSchedulesWithPrice : offer.getRouteSchedulesWithPrices()) {
            scheduleRate = new ScheduleRate();
            scheduleRate.setSchedule(mapRouteSchedule(routeSchedulesWithPrice.getRouteScheduleFull()));
            scheduleRate.setPrices(mapPrices(routeSchedulesWithPrice.getPrice()));
            scheduleRate.setTotalPriceUSD(routeSchedulesWithPrice.getPrice().getTotal());
            scheduleRate.setTotalBaseOceanFreightPriceUSD(routeSchedulesWithPrice.getPrice().getTotalbas());
            scheduleRates.add(scheduleRate);
        }

        Date validFromDate = null;
        Date validToDate = null;
        try {
            if (offer.getProductOffer().getValidFromDate() != null) {
                validFromDate = formatDate.parse(offer.getProductOffer().getValidFromDate());
            }
            if (offer.getProductOffer().getValidToDate() != null) {
                validToDate = formatDate.parse(offer.getProductOffer().getValidToDate());
            }
        } catch (ParseException ex) {
            log.warn(ex.getMessage());
        }

        return SpotRates.builder()
                .spotRateId(String.valueOf(offer.getProductOffer().getOfferId()))
                .carrierScac(offer.getProductOffer().getBrandScac())
                .originUnloc(offer.getProductOffer().getOriginUnLocCode())
                .originDisplayName(offer.getProductOffer().getOriginDisplayName())
                .destinationUnloc(offer.getProductOffer().getDestinationUnLocCode())
                .destinationDisplayName(offer.getProductOffer().getDestinationDisplayName())
                .validFromDate(validFromDate)
                .validToDate(validToDate)
                .termsAndConditionsUrl("")
                .scheduleRates(scheduleRates)
                .build();
    }

    private Schedule mapRouteSchedule(RouteScheduleFull routeScheduleFull) {
        //Map Schedule
        Schedule schedule = new Schedule();
        com.inttra.mercury.booking.carrierspotrates.model.canonical.ScheduleDetail scheduleDetail = null;
        schedule.setFromLocation(routeScheduleFull.getFromLocation().getSiteName());
        schedule.setToLocation(routeScheduleFull.getToLocation().getSiteName());
        schedule.setDepartureDate(routeScheduleFull.getFromLocation().getDate()
                .concat("T")
                .concat(routeScheduleFull.getFromLocation().getTime()));
        schedule.setArrivalDate(routeScheduleFull.getToLocation().getDate()
                .concat("T")
                .concat(routeScheduleFull.getToLocation().getTime()));

        schedule.setVessel(routeScheduleFull.getVessel().getName());
        schedule.setVoyageNumber(routeScheduleFull.getVoyageNumber());
        try {
            schedule.setTransitTimeInDays(Double.parseDouble(routeScheduleFull.getTransitTime()) / 1440);
        } catch (NumberFormatException ex) {
            log.warn(ex.getMessage());
            schedule.setTransitTimeInDays(0);
        }

        List<com.inttra.mercury.booking.carrierspotrates.model.canonical.ScheduleDetail> scheduleDetailList = new ArrayList<>();
        for (com.inttra.mercury.booking.carrierspotrates.model.maersk.ScheduleDetail detail :
                routeScheduleFull.getScheduleDetails()) {
            scheduleDetail = new com.inttra.mercury.booking.carrierspotrates.model.canonical.ScheduleDetail();
            scheduleDetail.setFromLocation(detail.getFromLocation().getSiteName());
            scheduleDetail.setToLocation(detail.getToLocation().getSiteName());

              /*  scheduleDetail.setDepartureDateTime(detail.getFromLocation().getDate()
                                .concat("T")
                                .concat(detail.getFromLocation().getTime()));
                scheduleDetail.setArrivalDateTime(detail.getToLocation().getDate()
                        .concat("T")
                        .concat(detail.getFromLocation().getTime())); */

            scheduleDetail.setVessel(detail.getTransport().getVessel().getName());
            scheduleDetail.setVoyageNumber(detail.getTransport().getVoyageNumber());

            scheduleDetailList.add(scheduleDetail);
        }
        schedule.setScheduleDetails(scheduleDetailList);
        return schedule;
    }

    private List<com.inttra.mercury.booking.carrierspotrates.model.canonical.Price> mapPrices(com.inttra.mercury.booking.carrierspotrates.model.maersk.Price maerskPrice) {

        List<com.inttra.mercury.booking.carrierspotrates.model.canonical.Price> priceList = new ArrayList<>();
        List<PriceLineItem> priceLineItemList = new ArrayList<>();

        if (maerskPrice.getSurcharges_per_doc() != null && maerskPrice.getSurcharges_per_doc().size() > 0) {
            for (Surcharge_Per_Doc surchargePerDoc : maerskPrice.getSurcharges_per_doc()) {
                priceLineItemList.add(mapPriceLineItem(surchargePerDoc.getChargedescription()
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

        com.inttra.mercury.booking.carrierspotrates.model.canonical.Price price;
        for (Price_Per_Container pricePerContainer : maerskPrice.getPrices_per_container()) {
            price = new com.inttra.mercury.booking.carrierspotrates.model.canonical.Price();
            price.setPriceId(pricePerContainer.getPriceid());
            price.setContainerType(pricePerContainer.getContainersizetype());

            try {
                if (pricePerContainer.getPriceValidFromDate() != null)
                    price.setPriceValidFromDate(formatDate.parse(pricePerContainer.getPriceValidFromDate()));
            } catch (ParseException ex) {
                log.warn(ex.getMessage());
            }

            //add Bas
            priceLineItemList.add(mapPriceLineItem(pricePerContainer.getBas().getChargedescription()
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

                    priceLineItemList.add(mapPriceLineItem(surchargepercontainer.getChargedescription()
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
            price.setPriceLineItems(priceLineItemList);
            price.setTotalBaseOceanFreightPriceUSD(maerskPrice.getTotalbas());
            price.setTotalPriceUSD(maerskPrice.getTotal());
            priceList.add(price);

        }
        return priceList;

    }

    private PriceLineItem mapPriceLineItem(String chargeDescription
            , String chargeType
            , String currency
            , String rateType
            , int quantity
            , double amount
            , double amountUsd
            , double rate
            , double rateUsd) {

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

}
