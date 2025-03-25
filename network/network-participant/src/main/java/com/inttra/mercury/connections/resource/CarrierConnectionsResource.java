package com.inttra.mercury.connections.resource;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.LOAFile;
import com.inttra.mercury.connections.model.carrierconnections.BulkApprovalRequest;
import com.inttra.mercury.connections.model.carrierconnections.BulkDeMapRequest;
import com.inttra.mercury.connections.model.carrierconnections.BulkDeclineRequest;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionDetail;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequestExport;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequests;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType;
import com.inttra.mercury.connections.model.carrierconnections.ServiceModule;
import com.inttra.mercury.connections.model.carrierconnections.StatusReason;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.DataFieldType;
import com.inttra.mercury.connections.service.CarrierConnectionRequestsMigrationService;
import com.inttra.mercury.connections.service.CarrierConnectionService;
import com.inttra.mercury.connections.service.ConnectionRulesReadService;
import com.inttra.mercury.connections.service.ConnectionService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.StreamingOutput;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.connections.service.Utils.getCsvObjectWriter;
import static com.inttra.mercury.connections.utils.LegacyRoleConstants.CARRIER_ACCOUNT_APPROVAL_VIEW;
import static com.inttra.mercury.connections.utils.LegacyRoleConstants.CARRIER_STAFF;
import static com.inttra.mercury.util.CommonConstants.CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE;
import static com.inttra.mercury.util.CommonConstants.CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE;
import static com.inttra.mercury.util.CommonConstants.CARRIER_SUPER_USER_LEGACY_ROLE;
import static com.inttra.mercury.util.CommonConstants.COMPANY_USER_ADMIN_ROLE;
import static com.inttra.mercury.util.CommonConstants.NETWORK_ADMIN_ROLE;

@Path("/carrierconnections")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class CarrierConnectionsResource {

    private static final int BATCH_SIZE_FOR_EXPORTS = 500;
    private static final int MAX_ITERATIONS_FOR_EXPORTS = 200; // 500 X 200 = 100000
    private static final String CONNECTION_REQUESTS_EXPORT_FILE_NAME = "connection_requests.csv";

    private CarrierConnectionService connectionService;
    private ConnectionService connManagementService;
    private CarrierConnectionRequestsMigrationService migrationService;
    private ConnectionRulesReadService connectionRulesService;

    private static final DateTimeFormatter QUERY_PARAM_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Inject
    public CarrierConnectionsResource(CarrierConnectionService connectionService,
                                      ConnectionService connManagementService,
                                      CarrierConnectionRequestsMigrationService migrationService,
                                      ConnectionRulesReadService connectionRulesService) {
        this.connectionService = connectionService;
        this.connManagementService = connManagementService;
        this.migrationService = migrationService;
        this.connectionRulesService = connectionRulesService;
    }

    @GET
    @Timed
    @Path("/participant/modules")
    @RolesAllowed({NETWORK_ADMIN_ROLE,
            COMPANY_USER_ADMIN_ROLE,
            CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE,
            CARRIER_ACCOUNT_APPROVAL_VIEW,
            CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE,
            CARRIER_SUPER_USER_LEGACY_ROLE,
            CARRIER_STAFF})
    public List<ServiceModule> getParticipantModules(@Context SecurityContext securityContext,
                                                     @Valid @Positive @QueryParam("customerNetworkParticipantId") int customerNetworkParticipantId,
                                                     @Valid @Positive @QueryParam("carrierNetworkParticipantId") int carrierNetworkParticipantId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return connectionService.getModules(loggedInUser, customerNetworkParticipantId, carrierNetworkParticipantId);
    }

    @GET
    @Timed
    @Path("/carriers")
    @RolesAllowed({NETWORK_ADMIN_ROLE, COMPANY_USER_ADMIN_ROLE})
    public List<NetworkParticipant> getAvailableCarriers(@Context SecurityContext securityContext,
                                                         @Valid @Positive @QueryParam("customerNetworkParticipantId") int customerNetworkParticipantId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return connectionService.getAvailableCarriers(loggedInUser, customerNetworkParticipantId);
    }

    @GET
    @Timed
    @Path("/participant/datafields")
    @RolesAllowed({NETWORK_ADMIN_ROLE,
            COMPANY_USER_ADMIN_ROLE,
            CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE,
            CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE,
            CARRIER_SUPER_USER_LEGACY_ROLE})
    public List<DataField> getParticipantDataFields(@Context SecurityContext securityContext,
                                                 @Valid @Positive @QueryParam("customerNetworkParticipantId") int customerNetworkParticipantId,
                                                 @Valid @Positive @QueryParam("carrierNetworkParticipantId") int carrierNetworkParticipantId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return connectionService.getDataFields(loggedInUser, customerNetworkParticipantId, carrierNetworkParticipantId);
    }

    @POST
    @Timed
    @Path("/participant/loa")
    @RolesAllowed({NETWORK_ADMIN_ROLE, COMPANY_USER_ADMIN_ROLE})
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public LOAFile uploadLOA(@Context SecurityContext securityContext,
                              @FormDataParam("file") InputStream uploadedInputStream,
                              @FormDataParam("file") FormDataContentDisposition fileDetail,
                              @Valid @Positive @QueryParam("fileId") Integer fileId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        try {
            LOAFile loaFile = fileId != null && fileId > 0 ?
                    connectionService.updateLOAFile(loggedInUser, uploadedInputStream.readAllBytes(), fileDetail.getFileName(), fileId) :
                    connectionService.addLoaFile(loggedInUser, uploadedInputStream.readAllBytes(), fileDetail.getFileName());
            return loaFile;
        } catch (IOException e) {
            throw new IllegalArgumentException("Uploaded Stream issue: ", e);
        }
    }

    @GET
    @Timed
    @Path("/participant/loa")
    @RolesAllowed({NETWORK_ADMIN_ROLE,
            COMPANY_USER_ADMIN_ROLE,
            CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE,
            CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE,
            CARRIER_SUPER_USER_LEGACY_ROLE})
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response downloadLOA(@Context SecurityContext securityContext, @Valid @Positive @QueryParam("fileId") Integer fileId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        LOAFile loaFile = connectionService.getLOAFile(loggedInUser, fileId);
        return Response.ok(loaFile.getFile())
                .header("Content-Disposition",String.format("attachment; filename=\"%s\"", loaFile.getFileName()))
                .build();
    }

    @DELETE
    @Timed
    @Path("/participant/loa")
    @RolesAllowed({NETWORK_ADMIN_ROLE, COMPANY_USER_ADMIN_ROLE})
    public void deleteLOA(@Context SecurityContext securityContext, @Valid @Positive @QueryParam("fileId") Integer fileId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        connectionService.deleteLoaFile(loggedInUser, fileId);
    }

    @GET
    @Timed
    @Path("/requests/customer/{customerNetworkParticipantId}")
    @RolesAllowed({NETWORK_ADMIN_ROLE, COMPANY_USER_ADMIN_ROLE})
    public CarrierConnectionRequests getCarrierConnectionRequestsByCustomer(@Context SecurityContext securityContext,
                                                                            @Valid @Positive @PathParam("customerNetworkParticipantId") int customerNetworkParticipantId,
                                                                            @QueryParam("sortByFieldNames") List<String> sortByFieldNames,
                                                                            @QueryParam("f_cust_npId") List<Integer> filteredCustomerNetworkParticipantIds,
                                                                            @QueryParam("f_carr_npId") List<Integer> filteredCarrierNetworkParticipantIds,
                                                                            @QueryParam("carrier") String carrierName,
                                                                            @QueryParam("status") String status,
                                                                            @QueryParam("loaStatus") String loaStatus,
                                                                            @QueryParam("sortOrder") String sortOrder,
                                                                            @Valid @QueryParam("offset") int offset,
                                                                            @Valid @Positive @QueryParam("batchSize") int batchSize) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        offset = offset < 0 ? 0: offset; // default offset
        return connectionService.getCarrierConnectionRequestsForCustomer(loggedInUser, customerNetworkParticipantId,
                filteredCustomerNetworkParticipantIds,
                filteredCarrierNetworkParticipantIds,
                sortByFieldNames,
                carrierName,
                status,
                loaStatus,
                sortOrder,
                offset, batchSize);
    }

    @GET
    @Timed
    @Path("/requests/carrier/{carrierNetworkParticipantId}")
    @RolesAllowed({NETWORK_ADMIN_ROLE,
            COMPANY_USER_ADMIN_ROLE,
            CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE,
            CARRIER_ACCOUNT_APPROVAL_VIEW,
            CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE,
            CARRIER_SUPER_USER_LEGACY_ROLE,
            CARRIER_STAFF})
    public CarrierConnectionRequests getCarrierConnectionRequestsByCarrier(@Context SecurityContext securityContext,
                                                                            @Valid @Positive @PathParam("carrierNetworkParticipantId") int carrierNetworkParticipantId,
                                                                            @QueryParam("f_carr_npId") List<Integer> filteredCarrierNetworkParticipantIds,
                                                                            @QueryParam("f_cust_npId") List<Integer> filteredCustomerNetworkParticipantIds,
                                                                            @QueryParam("sortByFieldNames") List<String> sortByFieldNames,
                                                                            @QueryParam("status") String status,
                                                                            @QueryParam("fromDate") String fromDateStr,
                                                                            @QueryParam("toDate") String toDateStr,
                                                                            @QueryParam("customerCountryName") String customerCountryName,
                                                                            @QueryParam("sortOrder") String sortOrder,
                                                                            @Valid @QueryParam("offset") int offset,
                                                                            @Valid @Positive @QueryParam("batchSize") int batchSize) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        offset = offset < 0 ? 0: offset; // default offset
        return connectionService.getCarrierConnectionRequestsForCarrier(loggedInUser, carrierNetworkParticipantId,
                filteredCarrierNetworkParticipantIds,
                filteredCustomerNetworkParticipantIds,
                sortByFieldNames,
                status,
                convertToDate(fromDateStr),
                convertToDate(toDateStr),
                customerCountryName,
                sortOrder,
                offset,
                batchSize);
    }

    @GET
    @Timed
    @Path("/requests/carrier/{carrierNetworkParticipantId}/export")
    @RolesAllowed({NETWORK_ADMIN_ROLE,
            COMPANY_USER_ADMIN_ROLE,
            CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE,
            CARRIER_ACCOUNT_APPROVAL_VIEW,
            CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE,
            CARRIER_SUPER_USER_LEGACY_ROLE,
            CARRIER_STAFF})
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response getCarrierConnectionRequestsByCarrierExport(@Context SecurityContext securityContext,
                                                                           @Valid @Positive @PathParam("carrierNetworkParticipantId") int carrierNetworkParticipantId,
                                                                           @QueryParam("f_carr_npId") List<Integer> filteredCarrierNetworkParticipantIds,
                                                                           @QueryParam("f_cust_npId") List<Integer> filteredCustomerNetworkParticipantIds,
                                                                           @QueryParam("status") String status,
                                                                           @QueryParam("fromDate") String fromDateStr,
                                                                           @QueryParam("toDate") String toDateStr,
                                                                           @QueryParam("customerCountryName") String customerCountryName
                                                                           ) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        StreamingOutput streamingOutput = new StreamingOutput() {
            @Override
            public void write(OutputStream output) throws IOException, WebApplicationException {
                boolean firstBatch = true;
                ObjectWriter writer = null;

                int offset = 0;
                int counter = 0;
               List<DataField> customDataFields = connectionRulesService.getParticipantMasterDataFields(loggedInUser, carrierNetworkParticipantId, Arrays.asList(CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE,
                                CARRIER_ACCOUNT_APPROVAL_VIEW,
                                CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE,
                                CARRIER_SUPER_USER_LEGACY_ROLE,
                                CARRIER_STAFF))
                        .stream()
                        .filter(Objects::nonNull)
                        .filter(dataField -> DataFieldType.Custom.equals(dataField.getFieldType()))
                        .collect(Collectors.toList());

                List<String> customColumns = customDataFields.stream().map(DataField::getDisplayName).collect(Collectors.toList());
                Writer bufferedWriter = new BufferedWriter(new OutputStreamWriter(output, Charset.forName("UTF-8")));
                while (counter <= MAX_ITERATIONS_FOR_EXPORTS) {
                    counter++;
                    CarrierConnectionRequests carrierConnectionRequests = connectionService.getCarrierConnectionRequestsForCarrier(loggedInUser, carrierNetworkParticipantId,
                            filteredCarrierNetworkParticipantIds,
                            filteredCustomerNetworkParticipantIds,
                            Collections.emptyList(),
                            status,
                            convertToDate(fromDateStr),
                            convertToDate(toDateStr),
                            customerCountryName,
                            null,
                            offset,
                            BATCH_SIZE_FOR_EXPORTS);

                    if(carrierConnectionRequests.getBatchSize() <= 0) {
                        // No new transactions found. so break the loop
                        break;
                    }
                    offset = offset + carrierConnectionRequests.getBatchSize();
                    writer = getCsvObjectWriter(CarrierConnectionRequestExport.class, firstBatch, customColumns); // Header is true only for first batch.
                    List<CarrierConnectionRequestExport> exportList = carrierConnectionRequests.getRequests()
                            .stream().filter(Objects::nonNull).map(CarrierConnectionRequest::buildCarrierConnectionRequestForExport).collect(Collectors.toList());
                    writer.writeValues(bufferedWriter).writeAll(exportList.toArray());
                    bufferedWriter.flush();
                    firstBatch = false;
                }
            }
        };

        return Response.ok(streamingOutput)
                .header("Content-Disposition",String.format("attachment; filename=\"%s\"", CONNECTION_REQUESTS_EXPORT_FILE_NAME))
                .build();

    }


    @GET
    @Timed
    @Path("/request/{requestId}")
    @RolesAllowed({NETWORK_ADMIN_ROLE,
            COMPANY_USER_ADMIN_ROLE,
            CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE,
            CARRIER_ACCOUNT_APPROVAL_VIEW,
            CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE,
            CARRIER_SUPER_USER_LEGACY_ROLE,
            CARRIER_STAFF})
    public CarrierConnectionRequest getCarrierConnectionRequestById(@Context SecurityContext securityContext,
                                                                @Valid @Positive @PathParam("requestId") int requestId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return connectionService.getCarrierConnectionRequestById(loggedInUser, requestId);
    }

    @POST
    @Timed
    @Path("/request")
    @RolesAllowed({NETWORK_ADMIN_ROLE, COMPANY_USER_ADMIN_ROLE,CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE,CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE})
    public CarrierConnectionRequest upsertCarrierConnectionRequest(@Context SecurityContext securityContext,
                                                                   @Valid @NotNull CarrierConnectionRequest carrierConnectionRequest) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return connectionService.upsertCarrierConnectionRequest(loggedInUser, carrierConnectionRequest);
    }

    @POST
    @Timed
    @Path("/bulkapprove")
    @RolesAllowed({NETWORK_ADMIN_ROLE,
            COMPANY_USER_ADMIN_ROLE,
            CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE,
            CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE})
    public void approveBulkConnections(@Context SecurityContext securityContext, @Valid @NotNull BulkApprovalRequest bulkApprovalRequest) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        connManagementService.approveConnectionsInBulk(loggedInUser, bulkApprovalRequest);
    }

    @POST
    @Timed
    @Path("/bulkdecline")
    @RolesAllowed({NETWORK_ADMIN_ROLE,
            COMPANY_USER_ADMIN_ROLE,
            CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE,
            CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE})
    public void declineBulkConnections(@Context SecurityContext securityContext, @Valid @NotNull BulkDeclineRequest bulkDeclineRequest) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        connManagementService.declineConnectionsInBulk(loggedInUser, bulkDeclineRequest);
    }

    @POST
    @Timed
    @Path("/bulkdemap")
    @RolesAllowed({NETWORK_ADMIN_ROLE})
    public void demapBulkConnections(@Context SecurityContext securityContext, @Valid @NotNull BulkDeMapRequest bulkDeMapRequest) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        connManagementService.deMapConnectionsInBulk(loggedInUser, bulkDeMapRequest);
    }

    @POST
    @Timed
    @Path("/manage")
    @RolesAllowed({NETWORK_ADMIN_ROLE,
            COMPANY_USER_ADMIN_ROLE,
            CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE,
            CARRIER_SECURITY_ADMINISTRATOR_LEGACY_ROLE})
    public void manageConnections(@Context SecurityContext securityContext, @Valid @NotNull CarrierConnectionDetail connectionDetail) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        connManagementService.manageConnections(loggedInUser, connectionDetail);
    }

    @GET
    @Timed
    @Path("/status-reason")
    public List<StatusReason> getStatusReason(@Context SecurityContext securityContext, @Valid @NotNull @QueryParam("status") ConnectionRequestStatusType mappingStatus) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return connectionService.getStatusReasonList(mappingStatus);
    }

    @POST
    @Timed
    @Path("/migrate/{customerNetworkParticipantId}")
    public Map<String, String > migrateConnectionRequests(@Context SecurityContext securityContext,
                                                          @Valid @NotNull @Positive @PathParam("customerNetworkParticipantId") Integer customerNetworkParticipantId,
                                                          @QueryParam("override") boolean override,
                                                          @QueryParam("mockedloaid") Integer mockedloaId,
                                                          @QueryParam("carrierInttraCompanyId") Integer carrierInttraCompanyId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        return migrationService.migrateCustomerConnectionRequests(loggedInUser, customerNetworkParticipantId, override,
                carrierInttraCompanyId, mockedloaId);
    }



    private LocalDate convertToDate(String dateStr) {
        try {
            return !Strings.isNullOrEmpty(dateStr) ? LocalDate.parse(dateStr, QUERY_PARAM_DATE_FORMAT) : null;
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid Date format", e);
        }
    }

}
