package com.inttra.mercury.sso.resources;

import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Singleton
@Path("/SSO")
@Produces(MediaType.TEXT_HTML)
@Slf4j
public class SSOServiceResource {
}
