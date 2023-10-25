package com.inttra.mercury.networkparticipant.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.auth.model.InttraPrincipal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class NetworkParticipantAttribute {

    private int id;

    @Min(value = 1, message = "Invalid NetworkParticipantId")
    private int networkParticipantId;

    @NotBlank
    private String name;

    @NotBlank
    @Length(max = 256, message = "Too long value : NetworkAttribute Value, Max accepted characters: 256")
    private String value;

    private boolean active;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDate;

    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDate;

    private String lastModifiedBy;

    @JsonIgnore
    public void addAudit(InttraPrincipal inttraPrincipal, boolean create) {
        if(create) {
            this.createdDate = Date.from(Instant.now());
            this.createdBy = inttraPrincipal.calcFullName();
        }
        this.lastModifiedDate = Date.from(Instant.now());
        this.lastModifiedBy = inttraPrincipal.calcFullName();
    }
}
