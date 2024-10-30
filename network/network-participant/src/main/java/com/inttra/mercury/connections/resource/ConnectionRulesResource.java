package com.inttra.mercury.connections.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.ParticipantConnectionRules;
import com.inttra.mercury.connections.model.connectionrules.ParticipantConnectionRulesStatus;
import com.inttra.mercury.connections.model.connectionrules.ParticipantCustomFields;
import com.inttra.mercury.connections.model.connectionrules.ParticipantExcludedCountries;
import com.inttra.mercury.connections.model.connectionrules.ParticipantLOA;
import com.inttra.mercury.connections.service.ConnectionRulesMigrationService;
import com.inttra.mercury.connections.service.ConnectionRulesService;
import com.inttra.mercury.geography.model.CountryBasics;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Singleton;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.connections.utils.LegacyRoleConstants.CARRIER_SECURITY_ADMINISTRATOR;
import static com.inttra.mercury.connections.utils.LegacyRoleConstants.CARRIER_STAFF;

@Singleton
@Path("/connectionrules")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class ConnectionRulesResource {

    private final ConnectionRulesService rulesService;
    private final ConnectionRulesMigrationService migrationService;

    @Inject
    public ConnectionRulesResource(final ConnectionRulesService rulesService, final ConnectionRulesMigrationService migrationService) {
        this.rulesService = rulesService;
        this.migrationService = migrationService;
    }


    @GET
    @Timed
    @Path("/excludedcountries/{networkParticipantId}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public ParticipantExcludedCountries getExcludedCountries(@Context SecurityContext context, @PathParam("networkParticipantId") @Valid @Positive int networkParticipantId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return rulesService.getParticipantExcludedCountries(inttraPrincipal, networkParticipantId);
    }

    @POST
    @Timed
    @Path("/excludedcountries/refresh")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public ParticipantExcludedCountries refreshExcludedCountries(@Context SecurityContext context, @Valid @NotNull ParticipantExcludedCountries pExcludedCountries) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return rulesService.refreshParticipantExcludedCountries(inttraPrincipal, pExcludedCountries);
    }

    @GET
    @Timed
    @Path("/customfields/{networkParticipantId}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN",CARRIER_STAFF,CARRIER_SECURITY_ADMINISTRATOR})
    public ParticipantCustomFields getParticipantCustomFields(@Context SecurityContext context, @PathParam("networkParticipantId") @Valid @Positive int networkParticipantId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return rulesService.getParticipantCustomFields(inttraPrincipal,networkParticipantId);
    }

    @POST
    @Timed
    @Path("/customfields/refresh")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public ParticipantCustomFields refreshParticipantCustomFields(@Context SecurityContext context, @Valid @NotNull ParticipantCustomFields participantCustomFields) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return rulesService.refreshParticipantCustomFields(inttraPrincipal, participantCustomFields);
    }

    @GET
    @Timed
    @Path("/loa/{networkParticipantId}")
    public ParticipantLOA getParticipantLOADetails(@Context SecurityContext context, @PathParam("networkParticipantId") @Valid @Positive int networkParticipantId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return rulesService.getParticipantLOA(inttraPrincipal, networkParticipantId);
    }

    @POST
    @Timed
    @Path("/loa/{networkParticipantId}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN",CARRIER_STAFF,CARRIER_SECURITY_ADMINISTRATOR})
    public ParticipantLOA setParticipantLOADetails(@Context SecurityContext context,
                                                   @PathParam("networkParticipantId") @Valid @Positive int networkParticipantId,
                                                   @Valid @Pattern(regexp = "(true|false)", flags = Pattern.Flag.CASE_INSENSITIVE) @QueryParam("status") String status) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return rulesService.setParticipantLOA(inttraPrincipal,
                ParticipantLOA.builder()
                        .networkParticipantId(networkParticipantId)
                        .loaRequired(Boolean.valueOf(status))
                        .build());
    }

    @GET
    @Timed
    @Path("/rulesstatus/{networkParticipantId}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN",CARRIER_STAFF,CARRIER_SECURITY_ADMINISTRATOR})
    public ParticipantConnectionRulesStatus getParticipantConnectionRulesStatus(@Context SecurityContext context,
                                                                                @PathParam("networkParticipantId") @Valid @Positive int networkParticipantId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return rulesService.getParticipantConnectionRulesStatus(inttraPrincipal, networkParticipantId);
    }

    @POST
    @Timed
    @Path("/rulesstatus/{networkParticipantId}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN",CARRIER_SECURITY_ADMINISTRATOR})
    public ParticipantConnectionRulesStatus setParticipantConnectionRulesStatus(@Context SecurityContext context,
                                                   @PathParam("networkParticipantId") @Valid @Positive int networkParticipantId,
                                                   @Valid @Pattern(regexp = "(true|false)", flags = Pattern.Flag.CASE_INSENSITIVE) @QueryParam("status") String status) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return rulesService.setParticipantConnectionRulesStatus(inttraPrincipal,
                ParticipantConnectionRulesStatus.builder()
                        .networkParticipantId(networkParticipantId)
                        .status(Boolean.valueOf(status))
                        .statusDefined(true)
                        .build());
    }

    @GET
    @Timed
    @Path("/fields/{networkParticipantId}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN",CARRIER_STAFF,CARRIER_SECURITY_ADMINISTRATOR})
    public List<DataField> getParticipantMasterDataFields(@Context SecurityContext context,
                                                               @PathParam("networkParticipantId") @Valid @Positive int networkParticipantId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return rulesService.getParticipantMasterDataFields(inttraPrincipal, networkParticipantId);
    }

    @GET
    @Timed
    @Path("/countries/{networkParticipantId}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public List<CountryBasics> getCountries(@Context SecurityContext context,
                                            @PathParam("networkParticipantId") @Valid @Positive int networkParticipantId,
                                            @QueryParam("ruleId") String ruleId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return rulesService.getCountries(inttraPrincipal, networkParticipantId, ruleId);
    }

    @GET
    @Timed
    @Path("/participantrule/{networkParticipantId}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN",CARRIER_STAFF,CARRIER_SECURITY_ADMINISTRATOR})
    public ParticipantConnectionRules getParticipantConnectionRules(@Context SecurityContext context,
                                                                    @PathParam("networkParticipantId") @Valid @Positive int networkParticipantId,
                                                                    @QueryParam("ruleName") String ruleName) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        List<ConnectionRule> results = rulesService.getParticipantConnectionRules(inttraPrincipal, networkParticipantId, ruleName, true);
        return ParticipantConnectionRules.builder()
                .rules(results)
                .totalCount(results.size())
                .build();
    }

    @GET
    @Timed
    @Path("/rule/{networkParticipantId}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN",CARRIER_STAFF,CARRIER_SECURITY_ADMINISTRATOR})
    public ConnectionRule getConnectionRule(@Context SecurityContext context,
                                                  @PathParam("networkParticipantId") @Valid @Positive int networkParticipantId,
                                                  @QueryParam("ruleId") @Valid @NotBlank String ruleId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return rulesService.getConnectionRuleById(inttraPrincipal, networkParticipantId, ruleId);
    }

    @POST
    @Timed
    @Path("/rule/{networkParticipantId}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN",CARRIER_SECURITY_ADMINISTRATOR})
    public ConnectionRule upsertConnectionRule(@Context SecurityContext context,
                                            @PathParam("networkParticipantId") @Valid @Positive int networkParticipantId,
                                            @Valid @NotNull ConnectionRule connectionRule) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return rulesService.upsertConnectionRule(inttraPrincipal, networkParticipantId, connectionRule);
    }

    @DELETE
    @Timed
    @Path("/rule/{networkParticipantId}/{ruleId}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN",CARRIER_SECURITY_ADMINISTRATOR})
    public void deleteConnectionRule(@Context SecurityContext context,
                                               @PathParam("networkParticipantId") @Valid @Positive int networkParticipantId,
                                               @Valid @PathParam("ruleId") String ruleId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        rulesService.deleteConnectionRule(inttraPrincipal, networkParticipantId, ruleId);
    }

    @DELETE
    @Timed
    @Path("/rule/{networkParticipantId}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN",CARRIER_SECURITY_ADMINISTRATOR})
    public void deleteConnectionRules(@Context SecurityContext context,
                                     @PathParam("networkParticipantId") @Valid @Positive int networkParticipantId,
                                     @Valid @NotEmpty List<String> ruleIds) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        rulesService.deleteConnectionRules(inttraPrincipal, networkParticipantId, ruleIds);
    }


    @POST
    @Timed
    @Path("/rule/updatestatus/{networkParticipantId}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN",CARRIER_SECURITY_ADMINISTRATOR})
    public void updateRuleStatus(@Context SecurityContext context,
                                 @PathParam("networkParticipantId") @Valid @Positive int networkParticipantId,
                                 @QueryParam("ruleId") @Valid @NotBlank String ruleId,
                                 @QueryParam("status") @Valid @NotNull Boolean status) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        boolean statusValue = status == null ? false : status.booleanValue();
        rulesService.updateConnectionRuleStatus(inttraPrincipal, networkParticipantId, ruleId, statusValue);
    }

    @POST
    @Timed
    @Path(("migrate"))
    @RolesAllowed("NETWORK_ADMIN")
    public Map<Integer, Boolean> migrateConnectionRules(@Context SecurityContext context,
                                                        @Valid @NotEmpty @Size(min = 1, max = 50) List<Integer> carrierNetworkParticipantIds,
                                                        @QueryParam("override") boolean override) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        Map<Integer, Boolean> results = new HashMap<>();
        for (Integer participantId : carrierNetworkParticipantIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList())) {
            results.put(participantId, migrationService.migrateConnectionRules(inttraPrincipal, participantId, override));
        }
        return results;
    }

}
