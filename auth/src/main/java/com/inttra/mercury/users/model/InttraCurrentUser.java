package com.inttra.mercury.users.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InttraCurrentUser {

    private BigDecimal currentUserId;

    @Valid
    @NotNull
    private Integer userId;

    @Valid
    @NotEmpty
    @Size(max = 64, message = "Session Key cannot exceed 64 characters")
    private String sessionKey;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date loginDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastRequestDate;

    @Valid
    @NotNull
    private int companyId;
    private String iwSessionKey;

    @Size(max = 64, message = "LoginName cannot exceed 64 characters")
    private String loginName;
    private String server;
    private BigDecimal behalfUserId;
    private BigDecimal behalfCompanyId;
}
