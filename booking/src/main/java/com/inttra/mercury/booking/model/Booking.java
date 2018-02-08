package com.inttra.mercury.booking.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.util.CollectionSupport;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Booking {
	
	private List<BookingDetail> details = new ArrayList<BookingDetail>();
	
    public Booking(BookingDetail detail) {
    	this.details.add(detail);
    }
    
    public Booking(List<BookingDetail> details) {
    	this.details.addAll(details);
    }
    
    public void addDetail(BookingDetail detail) {
    	details.add(detail);
    }
    
    public Set<Party> calcAllParties() {
        return CollectionSupport.list(
            new SimpleParty(PartyRole.Shipper, getShipperId(), getShipperName()),
            new SimpleParty(PartyRole.Forwarder, getForwarderId(), getForwarderName()),
            new SimpleParty(PartyRole.Booker, getBookerId(), getBookerName()),
            new SimpleParty(PartyRole.Carrier, getCarrierId(), getCarrierName()))
            .stream()
            .filter(x -> x.getPartyId() != null)
            .collect(Collectors.toSet());
    }

    public Set<Party> calcValidRequestParties() {
        return CollectionSupport.list(
                new SimpleParty(PartyRole.Shipper, getShipperId(), getShipperName()),
                new SimpleParty(PartyRole.Forwarder, getForwarderId(), getForwarderName()),
                new SimpleParty(PartyRole.Booker, getBookerId(), getBookerName()))
                .stream()
                .filter(x -> x.getPartyId() != null)
                .collect(Collectors.toSet());
    }

    public Party calcCarrier() {
    	String carrierId = getCarrierId();
        if (carrierId != null) {
            return new SimpleParty(PartyRole.Carrier, carrierId, getCarrierName());
        } else {
            return null;
        }
    }
    
    public BookingState calcState() {
    	return CollectionSupport.lastOrNull(details, BookingDetail::getState);
    }
    
    public String getBookingId() {
    	return CollectionSupport.firstOrNull(details, BookingDetail::getBookingId);
    }
    
    public Date getExpiresOn() {
    	return CollectionSupport.firstOrNull(details, BookingDetail::getExpiresOn);
    }
    
    public String getBookerId() {
    	return CollectionSupport.firstOrNull(details, BookingDetail::getBookerId);
    }
    
    public String getBookerName() {
    	return CollectionSupport.firstOrNull(details, BookingDetail::getBookerName);
    }

    public String getCarrierId() {
    	return CollectionSupport.lastOrNull(details, BookingDetail::getCarrierId);
    }
    
    public String getCarrierName() {
    	return CollectionSupport.lastOrNull(details, BookingDetail::getCarrierName);
    }
    
    public String getCarrierReferenceNumber() {
    	return CollectionSupport.lastOrNull(details, BookingDetail::getCarrierReferenceNumber);
    }
    
    public String getForwarderId() {
    	return CollectionSupport.firstOrNull(details, BookingDetail::getForwarderId);
    }

    public String getForwarderName() {
    	return CollectionSupport.firstOrNull(details, BookingDetail::getForwarderName);
    }

    public String getShipperId() {
    	return CollectionSupport.firstOrNull(details, BookingDetail::getShipperId);
    }

    public String getShipperName() {
    	return CollectionSupport.firstOrNull(details, BookingDetail::getShipperName);
    }

    public Channel getChannel() {
    	return CollectionSupport.firstOrNull(details, BookingDetail::getChannel);
    }
}
