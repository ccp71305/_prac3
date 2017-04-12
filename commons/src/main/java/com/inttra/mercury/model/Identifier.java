package com.inttra.mercury.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.base.MoreObjects;
import com.google.common.base.Objects;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Identifier<T extends Enum<T>> {

    private String id;

    private T type;

    private String value;

    @JsonIgnore
    private int parentId;

    private Date effectiveFromUtc;

    private Date effectiveUntilUtc;

    private String status;

    private Date statusDateUtc;

    @Size(max = 35)
    private String statusBy;

    private Date createdDateUtc;

    @Size(max = 35)
    private String createdBy;

    private Date lastModifiedDateUtc;

    @Size(max = 35)
    private String lastModifiedBy;

}
