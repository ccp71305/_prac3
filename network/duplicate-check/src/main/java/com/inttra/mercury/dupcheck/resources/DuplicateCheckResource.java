package com.inttra.mercury.dupcheck.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.dupcheck.model.Lock;
import com.inttra.mercury.dupcheck.model.LockRequest;
import com.inttra.mercury.dupcheck.model.LockResponse;
import com.inttra.mercury.dupcheck.model.PermLockResponse;
import com.inttra.mercury.dupcheck.service.DupCheckService;
import lombok.extern.slf4j.Slf4j;

import javax.validation.Valid;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

@Singleton
@Path("/utility/duplicate-check")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class DuplicateCheckResource {
    private DupCheckService dupCheckService;

    @Inject
    public DuplicateCheckResource(DupCheckService dupCheckService) {
        this.dupCheckService = dupCheckService;
    }

    @POST
    @Timed
    @Path("/lock")
    public LockResponse acquireLock(@Valid LockRequest lockRequest) {
        return dupCheckService.acquireLock(lockRequest);
    }

    @POST
    @Timed
    @Path("/permlock")
    public PermLockResponse permLock(@Valid String data) {
        return dupCheckService.permLock(data);
    }

    @DELETE
    @Timed
    @Path("/delete")
    public void deleteLock(@QueryParam("data") String data) {
        dupCheckService.deleteLock(new Lock(data));
    }

    @DELETE
    @Timed
    @Path("/delete/all")
    public void deleteAllLocks() {
        dupCheckService.deleteAllLocks();
    }
}
