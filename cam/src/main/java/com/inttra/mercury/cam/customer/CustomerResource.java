package com.inttra.mercury.cam.customer;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.cam.core.HttpStatus;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.exceptions.NoInttraPrincipalInContextException;
import com.inttra.mercury.cam.core.model.PaginatedResult;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerSearchService;
import com.inttra.mercury.cam.customer.service.CustomerWriteService;
import lombok.extern.slf4j.Slf4j;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/customers")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CustomerResource {
    public static final String COUNT_HEADER = "X-Total-Count";
    public static final int SEARCH_RESULT_LIMIT = 50;
    public static final String SEARCH_RESULT_LIMIT_STR = "" + SEARCH_RESULT_LIMIT;

    private final CustomerWriteService customerWriteService;
    private final CustomerSearchService customerSearchService;

    @Inject
    public CustomerResource(CustomerWriteService customerWriteService, CustomerSearchService customerSearchService) {
        this.customerWriteService = customerWriteService;
        this.customerSearchService = customerSearchService;
    }

    @POST
    @Timed
    public Customer addCustomer(@Valid Customer customer) {
        try {
            return customerWriteService.addCustomer(customer);
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        } catch (CustomerWriteService.CannotAddCustomerException e) {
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
}
