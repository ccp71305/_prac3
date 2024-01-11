package com.inttra.mercury.audittrail.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.inttra.mercury.audittrail.serialize.EntitySerializer;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder()
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuditTrail<T> {

    private long id;

    @NotNull
    private Class<T> entityType;

    @NotEmpty
    private String displayName;

    @NotEmpty
    private String entityId;

    @NotEmpty
    private String attributeName;

    private String previousValue;

    private String newValue;

    @NotEmpty
    private String createdById;

    @NotEmpty
    private String createdByName;

    @NotNull
    private Date createdDate;

    private String entityDisplay;

    @NotNull
    @JsonSerialize(using = EntitySerializer.class)
    private T previousEntity;
}
