package com.inttra.mercury.booking.flow;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.carrierrule.model.CarrierRule;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.networkservices.format.model.Format;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FlowDefaults {
	private OffsetDateTime now = OffsetDateTime.now().withOffsetSameInstant(ZoneOffset.UTC);
	private String carrierReferenceNumber = TestSupport.genRandomString(String.format("CR_%4d%02d%02d_", now.getYear(), now.getMonthValue(), now.getDayOfMonth()));
	private String shipperReferenceNumber = TestSupport.genRandomString(String.format("SR_%4d%02d%02d_", now.getYear(), now.getMonthValue(), now.getDayOfMonth()));
	private String shipmentId = TestSupport.genRandomString(String.format("S_%4d%02d%02d_", now.getYear(), now.getMonthValue(), now.getDayOfMonth()));
	private List<TransactionParty> transactionParties;
	private List<Subscription> subscriptions;
	private List<NetworkParticipant> networkParticipants;
	private List<Format> formats;
	private List<IntegrationProfile> integrationProfiles;
	private List<IntegrationProfileFormat> integrationProfileFormats;
	private List<DefaultConnection> connections;
	private List<CarrierRule> carrierRules;
}
