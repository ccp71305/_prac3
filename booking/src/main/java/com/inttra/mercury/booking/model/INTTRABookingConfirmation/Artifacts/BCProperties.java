package com.inttra.mercury.booking.model.INTTRABookingConfirmation.Artifacts;

import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRABookingConfirmation.Types.BCPendingReasonType;
import com.inttra.mercury.booking.model.INTTRABookingConfirmation.Types.BCSplitReason;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ManifestFiler;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PartyIdentifier;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingConfirmationStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingResponseType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@NoArgsConstructor
@AllArgsConstructor
public class BCProperties {
    private String senderID;

    private String payloadID;

    private Date messageDate;

    private Date creationDate;

    private List<PartyIdentifier> partiesWithAccess = new ArrayList<PartyIdentifier>();

    private String inttraReference;

    private String currentVersionIdentifier;

    private BigInteger transactionSequence;

    private BookingResponseType bookingResponseType;

    private String bookingId;

    private String carrierReferenceNumber;

    private String shipmentId;

    private Date siDueDate;

    private Contact transactionContact;

    private Boolean cargoHazardousIndicator;

    private Boolean cargoControlledEnvironmentIndicator;

    private Boolean cargoEnvironmentalPollutantIndicator;

    private Boolean cargoOutofGaugeIndicator;

    private MoveType moveType;

    private Boolean splitIndicator;

    private BCSplitReason splitReason;

    private String splitSpecifics;

    private String splitDescription;

    private String splitParentInttraReference;

    private BCPendingReasonType pendingReason;

    private String pendingDescription;

    private ManifestFiler complianceDetails;

    public void addPartyWithAccess(PartyIdentifier partyIdentifier) {
        if (this.partiesWithAccess == null) {
            this.partiesWithAccess = new ArrayList<PartyIdentifier>();
        }
        this.partiesWithAccess.add(partyIdentifier);
    }
}
