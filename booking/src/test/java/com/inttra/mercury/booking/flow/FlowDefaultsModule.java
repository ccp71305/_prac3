package com.inttra.mercury.booking.flow;

import com.google.inject.AbstractModule;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasServiceImp;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.connections.ConnectionsService;
import com.inttra.mercury.booking.networkservices.format.FormatService;
import com.inttra.mercury.booking.networkservices.format.model.Format;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfileService;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.subscription.model.Subscription;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.mockito.Mockito;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class FlowDefaultsModule extends AbstractModule {

	private FlowDefaults defaults;

	@Override
	protected void configure() {

		if (defaults != null) {
			List<Subscription> subscriptions = defaults.getSubscriptions(); 
			if (subscriptions != null) {
				Map<Integer, List<Subscription>> byCompanyId = subscriptions
						.stream()
						.collect(Collectors.groupingBy(x -> x.getInttraCompanyId()));
				SubscriptionServiceImpl subscriptionService = Mockito.mock(SubscriptionServiceImpl.class);
				for (Map.Entry<Integer, List<Subscription>> entry : byCompanyId.entrySet()) {
					Mockito.when(subscriptionService.getSubscriptions(Mockito.eq(entry.getKey())))
					.thenReturn(entry.getValue());
				}
				bind(SubscriptionServiceImpl.class).toInstance(subscriptionService);
			}

			List<NetworkParticipant> networkParticipants = defaults.getNetworkParticipants();
			if (networkParticipants != null) {
				Map<String, List<NetworkParticipant>> byCompanyId = networkParticipants
						.stream()
						.collect(Collectors.groupingBy(x -> x.getInttraCompanyId()));
				Map<String, List<NetworkParticipant>> byScac = networkParticipants
						.stream()
						.filter(x -> StringUtils.isNotBlank(x.getScacCode()))
						.collect(Collectors.groupingBy(x -> x.getScacCode()));
				NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
				for (Map.Entry<String, List<NetworkParticipant>> entry : byCompanyId.entrySet()) {
					Mockito.when(networkParticipantService.getByInttraCompanyId(Mockito.eq(entry.getKey())))
					.thenReturn(Optional.of(entry.getValue().get(0)));
					Mockito.when(networkParticipantService.getOrganizations(Mockito.eq(entry.getKey()))).thenReturn(entry.getValue());
				}
				for (Map.Entry<String, List<NetworkParticipant>> entry : byScac.entrySet()) {
					Mockito.when(networkParticipantService.getByScacCode(Mockito.eq(entry.getKey())))
					.thenReturn(Optional.of(entry.getValue().get(0)));
				}
				for (NetworkParticipant networkParticipant : networkParticipants) {
					if (networkParticipant.getId() != 0) {
						Mockito.when(networkParticipantService.getByNetworkParticipantId(Mockito.eq(networkParticipant.getId()))).thenReturn(Optional.of(networkParticipant));
					}
				}
				bind(NetworkParticipantServiceImpl.class).toInstance(networkParticipantService);
			}
			
			List<Format> formats = defaults.getFormats();
			if (formats != null) {
				FormatService formatService = Mockito.mock(FormatService.class);
				for (Format format : formats) {
					Mockito.when(formatService.findFormat(Mockito.eq(format.getId()))).thenReturn(format);
				}
				bind(FormatService.class).toInstance(formatService);
			}
			
			List<IntegrationProfile> integrationProfiles = defaults.getIntegrationProfiles();
			if (integrationProfiles != null) {
				IntegrationProfileService integrationProfileService = Mockito.mock(IntegrationProfileService.class);
				for (IntegrationProfile integrationProfile : integrationProfiles) {
					Mockito.when(integrationProfileService.getIntegrationProfileById(
							Mockito.eq(String.valueOf(integrationProfile.getIntegrationProfileId()))))
					.thenReturn(integrationProfile);
				}
				bind(IntegrationProfileService.class).toInstance(integrationProfileService);
			}
			
			List<DefaultConnection> connections = defaults.getConnections();
			if (connections != null) {
				ConnectionsService connectionService = Mockito.mock(ConnectionsService.class);
				for (DefaultConnection connection : connections) {
					Mockito.when(connectionService.verify(
							Mockito.eq(String.valueOf(connection.getSourceInttraCompanyId())), 
							Mockito.eq(connection.getConnectionType()), 
							Mockito.eq(String.valueOf(connection.getTargetInttraCompanyId()))))
					.thenReturn(true);
				}
				bind(ConnectionsService.class).toInstance(connectionService);
			}
			
			List<OptionalValidation> carrierRules = defaults.getCarrierRules();
			if (carrierRules != null) {
				OptionalValidationsService optionalValidationsService = Mockito.mock(OptionalValidationsService.class);
				Map<String, List<OptionalValidation>> byCarrierId = carrierRules.stream().collect(Collectors.groupingBy(x -> x.getInttraCompanyId().toString()));
				for (Map.Entry<String, List<OptionalValidation>> entry : byCarrierId.entrySet()) {
					Mockito.when(optionalValidationsService.getOptionalValidations(Mockito.eq(entry.getKey())))
							.thenReturn(entry.getValue());
				}
				bind(OptionalValidationsService.class).toInstance(optionalValidationsService);
			}

			/*
			List<IntegrationProfileFormat> integrationProfileFormats = defaults.getIntegrationProfileFormats();
			if (integrationProfileFormats != null) {
				IntegrationProfileFormatService integrationProfileFormatService = Mockito.mock(IntegrationProfileFormatService.class);
				for (IntegrationProfileFormat integrationProfileFormat : integrationProfileFormats) {
					Mockito.when(integrationProfileFormatService.getIntegrationProfileFormat(Mockito.eq(String.valueOf(integrationProfileFormat.getIntegrationProfileFormatId())))).thenReturn(integrationProfileFormat);
				}
				bind(IntegrationProfileFormatService.class).toInstance(integrationProfileFormatService);
			}
		 */
			
			List<Alias> aliases = defaults.getAliases();
			if (aliases != null) {
				ParticipantsAliasServiceImp aliasService = Mockito.mock(ParticipantsAliasServiceImp.class);
				for (Alias alias : aliases) {
					Mockito.when(aliasService.getByAliasName(Mockito.eq(alias.getAlias()), Mockito.eq(alias.getOwnerId()))).thenReturn(Optional.of(alias));
				}
				bind(ParticipantsAliasServiceImp.class).toInstance(aliasService);
			}

		}
		
	}

}
