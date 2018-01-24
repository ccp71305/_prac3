package com.inttra.mercury.cam.customer;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.exceptions.NoInttraPrincipalInContextException;
import com.inttra.mercury.cam.core.model.PaginatedResult;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerImportService;
import com.inttra.mercury.cam.customer.service.CustomerSearchService;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.excel.ExcelRowsThresholdExceeded;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.resources.HttpStatus;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotEmpty;

import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Optional;

@Path("/customers")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CustomerResource {
    public static final String COUNT_HEADER = "X-Total-Count";
    public static final int SEARCH_RESULT_LIMIT = 50;
    public static final String SEARCH_RESULT_LIMIT_STR = "" + SEARCH_RESULT_LIMIT;

    private final CustomerService customerService;
    private final CustomerSearchService customerSearchService;
    private final CustomerImportService customerImportService;

    @Inject
    public CustomerResource(CustomerService customerService, CustomerSearchService customerSearchService, CustomerImportService customerImportService) {
        this.customerService = customerService;
        this.customerSearchService = customerSearchService;
        this.customerImportService = customerImportService;
    }

    @POST
    @Timed
    @RolesAllowed({"CUSTOMER_EDIT"})
    public Customer addCustomer(@Valid Customer customer) {
        try {
            return customerService.addCustomer(customer);
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        } catch (CustomerService.CannotAddCustomerException e) {
            throw new WebApplicationException(e.getMessage(), HttpStatus.UNPROCESSABLE_ENTITY);
        } catch (NoInttraPrincipalInContextException e) {
            throw new WebApplicationException(e, Response.Status.UNAUTHORIZED);
        }
    }

    @GET
    @Timed
    @RolesAllowed({"CUSTOMER_VIEW"})
    public Response getCustomers(@QueryParam("input") final String input,
                                 @QueryParam("onlyGlobal") boolean onlyGlobalCustomers,
                                 @Min(0) @DefaultValue("0")
                                 @QueryParam("from") Integer from,
                                 @Max(SEARCH_RESULT_LIMIT) @DefaultValue(SEARCH_RESULT_LIMIT_STR)
                                 @QueryParam("size") Integer size) {

        PaginatedResult<Customer> customers = customerSearchService.findCustomers(input, onlyGlobalCustomers, from, size);
        return Response.ok(customers.getItems())
                .header(COUNT_HEADER, String.valueOf(customers.getCount()))
                .build();
    }

    @GET
    @Timed
    @Path("/{customerKey}")
    @RolesAllowed({"CUSTOMER_VIEW"})
    public Optional<Customer> getCustomerByKey(@PathParam("customerKey") String customerKey) {
        return customerService.getByKey(customerKey);
    }

    @POST
    @Path("/getbulk")
    @RolesAllowed({"CUSTOMER_VIEW"})
    public List<Customer> getCustomersByKeys(@Context SecurityContext securityContext,
                                    @NotEmpty List<String> customerKeys) {
        return customerService.getByKeys(customerKeys);
    }

    @GET
    @Timed
    @Path("/alias/{alias}")
    @RolesAllowed({"CUSTOMER_VIEW"})
    public Optional<Customer> getCustomerByAlias(@PathParam("alias") String alias) {
        return customerService.getByAlias(alias);
    }

    @GET
    @Timed
    @Path("/{customerKey}/deletable")
    @RolesAllowed({"CUSTOMER_VIEW"})
    public Boolean isDeletable(@PathParam("customerKey") String customerKey) {
        return true;
    }

    @DELETE
    @Timed
    @Path("/{customerKey}")
    @RolesAllowed({"CUSTOMER_EDIT"})
    public void deleteCustomer(@PathParam("customerKey") String customerKey) {

    }

    @POST
    @Path("/import")
    @RolesAllowed({"CUSTOMER_EDIT"})
    public Response importCustomers(@Context SecurityContext securityContext,
                                    @Valid ExcelWorkbook workbook) {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            ImportResult importResult = customerImportService.importContracts(workbook, user);
            if (importResult.getValidationErrors().isEmpty()) {
                return Response.status(Response.Status.OK).entity(importResult).build();
            }
            return Response.status(HttpStatus.UNPROCESSABLE_ENTITY).entity(importResult).build();

        } catch (ExcelRowsThresholdExceeded e) {
            throw new BadRequestException(e.getMessage(), e);
        }
    }
}
