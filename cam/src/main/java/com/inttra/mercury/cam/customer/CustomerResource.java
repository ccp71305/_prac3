package com.inttra.mercury.cam.customer;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.cam.core.HttpStatus;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.exceptions.NoInttraPrincipalInContextException;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerSearchService;
import com.inttra.mercury.cam.customer.service.CustomerWriteService;
import lombok.extern.slf4j.Slf4j;

import javax.validation.Valid;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/customers")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CustomerResource {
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
    public List<Customer> getCustomers(@QueryParam("name") final String name,
                                       @QueryParam("onlyGlobal") boolean onlyGlobalCustomers) {
        return customerSearchService.findCustomers(name, onlyGlobalCustomers);
    }
}
