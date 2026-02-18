package com.inttra.mercury.visibility.inbound.model.cargo.visibility;

import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class CargoVisibilitySubscription {

    private String hashKey;

    private Date expiresOn;

    private Date createdOn;

    private Date modifiedOn;

    private String carrierBookingNumber;

    private String billOfLadingNumber;

    private SubscriptionState state;

    private SubscriptionSource type;

    private String subscriptionReference;

    private String carrierScac;

    private String carrierName;

    private String carrierIntttraId;

    private String originUNLOC;

    private String destinationUNLOC;

    private boolean enableLocationTracking;

    private String serviceType;

    private List<CargoVisibilityReference> references;

    private List<TransportLeg> transportLegs;

    private Set<String> requestedRecipients;

    private List<String> responseReason;
}
