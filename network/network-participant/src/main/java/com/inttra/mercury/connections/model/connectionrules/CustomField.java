package com.inttra.mercury.connections.model.connectionrules;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class CustomField {

    @NotBlank(message = "DisplayName cannot be empty")
    @Length(max = 128, message = "DisplayName can have maximum of 128 characters")
    private String displayName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDate;

    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDate;

    private String lastModifiedBy;

    @JsonIgnore
    public DataField buildDataField(String fieldName, int order) {
        return DataField.builder()
                .fieldName(fieldName)
                .displayName(displayName)
                .fieldType(DataFieldType.Custom)
                .order(order)
                .build();
    }
}
