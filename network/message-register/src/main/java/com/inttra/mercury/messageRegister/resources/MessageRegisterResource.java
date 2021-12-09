package com.inttra.mercury.messageRegister.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.messageRegister.model.MessageRegister;
import com.inttra.mercury.messageRegister.model.RegisterCreateResponse;
import com.inttra.mercury.messageRegister.model.RegisterRequest;
import com.inttra.mercury.messageRegister.model.RegisterUpdateResponse;
import com.inttra.mercury.messageRegister.service.MessageRegisterService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

@Singleton
@Path("/utility/message-register")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class MessageRegisterResource {
    private MessageRegisterService messageRegisterService;

    @Inject
    public MessageRegisterResource(MessageRegisterService messageRegisterService) {
        this.messageRegisterService = messageRegisterService;
    }

    @POST
    @Timed
    public RegisterCreateResponse registerCreate(@Valid RegisterRequest registerRequest) {
        try {
            return messageRegisterService.createMessageRegister(registerRequest);
        } catch (Exception ex) {
            log.error("Error in registerCreate, registerRequest - " + registerRequest, ex);
            throw ex;
        }
    }

    @PUT
    @Timed
    public RegisterUpdateResponse registerUpdate(@Valid RegisterRequest registerRequest) {
        return messageRegisterService.updateMessageRegister(registerRequest);
    }

    @DELETE
    @Timed
    @RolesAllowed("NETWORK_ADMIN")
    public void deleteRegister(@QueryParam("key") String key) {
        messageRegisterService.deleteMessageRegister(new MessageRegister(key));
    }

    @DELETE
    @Timed
    @RolesAllowed("NETWORK_ADMIN")
    @Path("/delete/all")
    public void deleteAllRegister() {
        messageRegisterService.deleteAllMessageRegisters();
    }
}
