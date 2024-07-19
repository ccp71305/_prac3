package com.inttra.mercury.booking.flow;

import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.format.model.Format;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormat;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FlowDefaults {
	private OffsetDateTime now = OffsetDateTime.now().withOffsetSameInstant(ZoneOffset.UTC);
	private List<TransactionParty> transactionParties;
	private List<Subscription> subscriptions;
	private List<NetworkParticipant> networkParticipants;
	private List<Format> formats;
	private List<IntegrationProfile> integrationProfiles;
	private List<IntegrationProfileFormat> integrationProfileFormats;
	private List<DefaultConnection> connections;
	private List<OptionalValidation> carrierRules;
	private List<Alias> aliases;
}
