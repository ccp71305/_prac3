package com.inttra.mercury.reportbridge.booking.services;

import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;

import java.util.function.Predicate;

public class FeedPredicates {

    public static final  Predicate<TransactionReference> CONTRACT_NUMBER;

    public static final  Predicate<TransactionReference> TARIFF_NUMBER;

    public static final  Predicate<TransactionReference> SHIPPER_REF_NUMBER;

    public static final  Predicate<TransactionReference> FORWARDER_REF_NUMBER;

    public static final  Predicate<TransactionReference> PURCHASE_ORDER_NUMBER;

    public static final  Predicate<TransactionReference> BILL_OF_LADING_NUMBER;

    public static final  Predicate<TransactionReference> CONTRACT_PARTY_REF_NUMBER;

    public static final  Predicate<TransactionReference> CONSIGNEE_REF_NUMBER;

    public static final  Predicate<TransportLeg> MAIN_CARRIAGE;

    public static final  Predicate<Location> PLACE_OF_RECEIPT;

    public static final  Predicate<Location> PLACE_OF_DELIVERY;

    static {
        CONTRACT_NUMBER = (tReference ->
                BRReferenceType.ContractNumber.toString().equalsIgnoreCase(tReference.calcReferenceType()) ||
                        BCReferenceType.ContractNumber.toString().equalsIgnoreCase(tReference.calcReferenceType()));

        TARIFF_NUMBER = (tReference ->
                BRReferenceType.FreightTariffNumber.toString().equalsIgnoreCase(tReference.calcReferenceType()) ||
                        BCReferenceType.FreightTariffNumber.toString().equalsIgnoreCase(tReference.calcReferenceType()));

        SHIPPER_REF_NUMBER = (tReference ->
                BRReferenceType.ShipperReferenceNumber.toString().equalsIgnoreCase(tReference.calcReferenceType()) ||
                        BCReferenceType.ShipperReferenceNumber.toString().equalsIgnoreCase(tReference.calcReferenceType()));

        FORWARDER_REF_NUMBER = (tReference ->
                BRReferenceType.FreightForwarderRefNumber.toString().equalsIgnoreCase(tReference.calcReferenceType()) ||
                        BCReferenceType.FreightForwarderRefNumber.toString().equalsIgnoreCase(tReference.calcReferenceType()));

        PURCHASE_ORDER_NUMBER = (tReference ->
                BRReferenceType.PurchaseOrderNumber.toString().equalsIgnoreCase(tReference.calcReferenceType()) ||
                        BCReferenceType.PurchaseOrderNumber.toString().equalsIgnoreCase(tReference.calcReferenceType()));

        BILL_OF_LADING_NUMBER = (tReference ->
                BRReferenceType.BillOfLadingNumber.toString().equalsIgnoreCase(tReference.calcReferenceType()) ||
                        BCReferenceType.BillOfLadingNumber.toString().equalsIgnoreCase(tReference.calcReferenceType()));

        CONTRACT_PARTY_REF_NUMBER = (tReference ->
                BRReferenceType.ContractPartyReferenceNumber.toString().equalsIgnoreCase(tReference.calcReferenceType()) ||
                        BCReferenceType.ContractPartyReferenceNumber.toString().equalsIgnoreCase(tReference.calcReferenceType()));

        CONSIGNEE_REF_NUMBER = (tReference ->
                BRReferenceType.ConsigneeReferenceNumber.toString().equalsIgnoreCase(tReference.calcReferenceType()) ||
                        BCReferenceType.ConsigneeReferenceNumber.toString().equalsIgnoreCase(tReference.calcReferenceType()));

        MAIN_CARRIAGE = (transportLeg -> TransportStageType.MainCarriage.equals(transportLeg.getStage()));

        PLACE_OF_RECEIPT = (location -> LocationType.PlaceOfReceipt.equals(location.getLocationType()));

        PLACE_OF_DELIVERY = (location -> LocationType.PlaceOfDelivery.equals(location.getLocationType()));

    }
}
