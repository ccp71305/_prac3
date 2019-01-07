package com.inttra.mercury.aw.uploads.application.status;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;
import javax.ws.rs.PathParam;
import javax.ws.rs.QueryParam;

@Data
@NoArgsConstructor
public final class InitTrackingCommand {
    @NotBlank
    @PathParam("id")
    private String uploadTrackingId;

    @NotBlank
    @PathParam("application")
    private String application;

    @NotBlank
    @PathParam("type")
    private String type;

    @NotBlank
    @QueryParam("fileName")
    private String fileName;

    @NotNull
    @QueryParam("inttraCompanyId")
    private Integer inttraCompanyId;
}