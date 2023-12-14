package com.inttra.mercury.connections.model.connectionrules;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.UniqueElements;

import jakarta.validation.constraints.Min;
import java.util.Date;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ParticipantExcludedCountries {

    @Min(value = 1, message = "Invalid NetworkParticipantId")
    private int networkParticipantId;

    @UniqueElements(message = "Country ids mush be unique")
    private List<Integer> excludedCountries;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDate;

    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDate;

    private String lastModifiedBy;

}
