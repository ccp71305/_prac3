package com.inttra.mercury.subscriptions.audit;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.base.Strings;
import com.inttra.mercury.util.JsonSupport;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder()
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuditTrail {

    public static final int VALUES_MAX_LENGTH = 5120;

    private long id;

    @NotNull
    @JsonIgnore
    private Class<?> type;

    @JsonIgnore
    private String entityClassName;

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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDate;

    @NotNull
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Object previousEntity;

    @JsonIgnore
    private String previousEntityStr; // Only used to load the data from DB as String and cast it respective object.

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String entityType;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Map<String, Object> additionalInfo;

    public String getEntityType() {
        if(Strings.isNullOrEmpty(this.entityType)) {
            this.entityType = this.type.getSimpleName();
        }
        return entityType;
    }

    public String getEntityClassName() {
        if(Strings.isNullOrEmpty(this.entityClassName)) {
            this.entityClassName = this.type.getTypeName();
        }
        return entityClassName;
    }

    public Class<?> getType() {
        if(this.type == null) {
            try {
                this.type =  Class.forName(this.getEntityClassName());
            } catch (ClassNotFoundException e) {
                throw new RuntimeException("Invalid class name");
            }
        }
        return this.type;
    }

    public Object getPreviousEntity() {
        if(this.previousEntity == null || this.previousEntity.getClass() != this.getType()) {
            this.previousEntity = buildPreviousEntity();
        }
        return previousEntity;
    }

    private Object buildPreviousEntity() {
        try {
            if(!Strings.isNullOrEmpty(this.previousEntityStr)) {
                return JsonSupport.fromJson(this.previousEntityStr, this.getType());
            }
        }
        catch (Exception ex) {
            // error while generating previous entity
        }
        return null;
    }

}