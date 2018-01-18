package com.inttra.mercury.cam.customer;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.exceptions.NoInttraPrincipalInContextException;
import com.inttra.mercury.cam.core.model.PaginatedResult;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerSearchService;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.resources.HttpStatus;
import lombok.extern.slf4j.Slf4j;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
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
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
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

    @Inject
    public CustomerResource(CustomerService customerService, CustomerSearchService customerSearchService) {
        this.customerService = customerService;
        this.customerSearchService = customerSearchService;
    }

    @POST
    @Timed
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
    public Optional<Customer> getCustomerByKey(@PathParam("customerKey") String customerKey) {
        return customerService.getByKey(customerKey);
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
    public Boolean isDeletable(@PathParam("customerKey") String customerKey) {
        return true;
    }

    @DELETE
    @Timed
    @Path("/{customerKey}")
    public void deleteCustomer(@PathParam("customerKey") String customerKey) {

    }
}
