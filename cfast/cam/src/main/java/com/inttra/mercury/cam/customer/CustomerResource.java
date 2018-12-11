package com.inttra.mercury.cam.customer;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.exceptions.NoInttraPrincipalInContextException;
import com.inttra.mercury.cam.core.exceptions.StaleDataException;
import com.inttra.mercury.cam.core.model.Bucket;
import com.inttra.mercury.cam.core.model.PaginatedResult;
import com.inttra.mercury.cam.core.service.message.ErrorMessagesService;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.model.CustomerAssociations;
import com.inttra.mercury.cam.customer.model.CustomerGrouping;
import com.inttra.mercury.cam.customer.service.CannotEditCustomerException;
import com.inttra.mercury.cam.customer.service.CustomerImportService;
import com.inttra.mercury.cam.customer.service.CustomerSearchService;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.excel.ExcelRowsThresholdExceeded;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.resources.HttpStatus;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotEmpty;

import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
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

import static com.inttra.mercury.cam.customer.model.CustomerGrouping.FirstLetter;

@Path("/customers")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Customer API")
public class CustomerResource {
    public static final String COUNT_HEADER = "X-Total-Count";
    public static final int SEARCH_RESULT_LIMIT = 100;
    public static final String SEARCH_RESULT_LIMIT_STR = "" + SEARCH_RESULT_LIMIT;

    private final CustomerService customerService;
    private final CustomerSearchService customerSearchService;
    private final CustomerImportService customerImportService;
    private final TenantContextFactory tenantContextFactory;

    @Inject
    public CustomerResource(CustomerService customerService,
                            CustomerSearchService customerSearchService,
                            CustomerImportService customerImportService,
                            TenantContextFactory tenantContextFactory) {
        this.customerService = customerService;
        this.customerSearchService = customerSearchService;
        this.customerImportService = customerImportService;
        this.tenantContextFactory = tenantContextFactory;
    }

    @POST
    @Timed
    @RolesAllowed({"CONNECTION_EDIT"})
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

    @PUT
    @Timed
    @RolesAllowed({"CONNECTION_EDIT"})
    @Path("/{customerKey}")
    public Customer updateCustomer(@PathParam("customerKey") String customerKey, @Valid Customer customer) {
        try {
            customer.setCustomerKey(customerKey);
            return customerService.updateCustomer(customer);
        } catch (CustomerNotFoundException e) {
            throw new NotFoundException(e);
        } catch (CannotEditCustomerException e) {
            throw new WebApplicationException(e.getMessage(), Response.Status.BAD_REQUEST);
        } catch (StaleDataException e) {
            throw new WebApplicationException(e, Response.Status.CONFLICT);
        }
    }

    @GET
    @Timed
    public Response getCustomers(@QueryParam("input") final String input,
                                 @QueryParam("header") String nameFirstLetter,
                                 @QueryParam("onlyGlobal") boolean onlyGlobalCustomers,
                                 @Min(0) @DefaultValue("0")
                                 @QueryParam("from") Integer from,
                                 @Max(SEARCH_RESULT_LIMIT) @DefaultValue(SEARCH_RESULT_LIMIT_STR)
                                 @QueryParam("size") Integer size) {

        PaginatedResult<Customer> customers = customerSearchService.findCustomers(input, nameFirstLetter, onlyGlobalCustomers, from, size);
        return Response.ok(customers.getItems())
                .header(COUNT_HEADER, String.valueOf(customers.getCount()))
                .build();
    }

    @GET
    @Timed
    @Path("/count")
    public Response getCount(@NotNull @QueryParam("groupBy") final CustomerGrouping customerGrouping, @QueryParam("input") final String searchInput) {
        if (customerGrouping == FirstLetter) {
            List<Bucket> countAggregate = customerSearchService.aggregateByNameFirstLetter(searchInput);
            return Response.ok(countAggregate)
                    .header(COUNT_HEADER, String.valueOf(countAggregate.size()))
                    .build();
        }
        throw new WebApplicationException("Invalid query param groupBy", Response.Status.BAD_REQUEST);
    }

    @GET
    @Timed
    @Path("/{customerKey}")
    public Optional<Customer> getCustomerByKey(@PathParam("customerKey") String customerKey) {
        return customerService.getByKey(customerKey);
    }

    @POST
    @Path("/getbulk")
    public List<Customer> getCustomersByKeys(@NotEmpty List<String> customerKeys) {
        return customerService.getByKeys(customerKeys);
    }

    @GET
    @Timed
    @Path("/alias/{alias}")
    public Optional<Customer> getCustomerByAlias(@PathParam("alias") String alias) {
        return customerService.getByAlias(alias);
    }

    @GET
    @Timed
    @Path("/{customerKey}/deletable")
    @Deprecated
    public Boolean isDeletable(@PathParam("customerKey") String customerKey) {
        return customerService.isDeletable(customerKey);
    }

    @GET
    @Timed
    @Path("/{customerKey}/associations")
    public CustomerAssociations getAssociations(@PathParam("customerKey") String customerKey) {
        return customerService.getAssociations(customerKey);
    }

    @DELETE
    @Timed
    @Path("/{customerKey}")
    @RolesAllowed({"CONNECTION_EDIT"})
    public void deleteCustomer(@PathParam("customerKey") String customerKey) {
        try {
            customerService.deleteCustomer(customerKey);
        } catch (CustomerNotFoundException e) {
            throw new NotFoundException(e.getMessage(), e);
        }
    }

    @POST
    @Path("/import")
    @RolesAllowed({"CONNECTION_EDIT"})
    public Response importCustomers(@Context SecurityContext securityContext, @Valid ExcelWorkbook workbook) {
        try {
            TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
            ImportResult importResult = customerImportService.importContracts(tenantContext, workbook);
            if (importResult.getValidationErrors().isEmpty()) {
                return Response.status(Response.Status.OK).entity(importResult).build();
            }
            return Response.status(HttpStatus.UNPROCESSABLE_ENTITY).entity(importResult).build();

        } catch (ExcelRowsThresholdExceeded e) {
            throw new BadRequestException(e.getMessage(), e);
        }
    }
}
