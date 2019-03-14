package com.inttra.atlantida.network.upload;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SimpleUploadTrackingInfo implements UploadTrackingInfo {
    private String fileName;
    private Integer inttraCompanyId;
    private String userLoginName;
    private String userName;
    private String userSurname;
}
