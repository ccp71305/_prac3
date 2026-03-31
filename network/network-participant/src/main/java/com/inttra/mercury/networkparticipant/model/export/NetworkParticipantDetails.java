package com.inttra.mercury.networkparticipant.model.export;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.base.Strings;
import com.inttra.mercury.excel.impl.Column;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.participantaddon.model.ParticipantAddonStatusType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Date;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NetworkParticipantDetails {

    private int id;

    @Column(index = 0, header = "Inttra Company ID", columnWidth = 30)
    private String inttraCompanyId;

    @Column(index = 1, header = "Company Name", columnWidth = 40)
    private String name;

    @Column(index = 2, header = "Address", columnWidth = 40)
    private String companyAddress;

    @Column(index = 3, header = "Contact", columnWidth = 40)
    private String companyContact;

    @Column(index = 4, header = "Active/Inactive", columnWidth = 20)
    private String status;

    @Column(index = 5, header = "Company's Primary Role", columnWidth = 40)
    private String primaryRole;

    @Column(index = 6, header = "Is Company HeadQuarter?", columnWidth = 40)
    private String isHeadquarterCompany;

    @Column(index = 7, header = "Government Tax ID Number", columnWidth = 40)
    private String governmentTaxID;

    @Column(index = 8, header = "Global Parent Company Name/ID", columnWidth = 40)
    private String globalParentCompanyNameId;

    @Column(index = 9, header = "Parent Company Name/ID", columnWidth = 40)
    private String parentCompanyNameId;

    @Column(index = 10, header = "Global Company Name/ID", columnWidth = 40)
    private String globalCompanyNameId;

    @Column(index = 11, header = "Entitlements", columnWidth = 60)
    private String companyEntitlements;

    @Column(index = 12, header = "Enabled Features", columnWidth = 30)
    private String enabledFeatures = "None";

     @Column(index = 13, header = "Value Bundle", columnWidth = 30)
    private String valueBundle = ParticipantAddonStatusType.NOT_ENROLLED.getValue();

    @Column(index = 14, header = "Created Date", columnWidth = 40)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDateUtc;

    @Column(index = 15, header = "Created By", columnWidth = 40)
    private String createdBy;

    @Column(index = 16, header = "Last Modified Date", columnWidth = 40)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    @Column(index = 17, header = "Last Modified By", columnWidth = 40)
    private String lastModifiedBy;


    public void setHeadquarter(boolean headquarter) {
        this.isHeadquarterCompany = headquarter ? "Yes" : "No";
    }

    public void setPrimaryRole(String primaryRole) {
        this.primaryRole = Arrays.stream(primaryRole.split(", ")).map(item -> {
            return NetworkFunctionCodeType.getValue(item);
        }).collect(Collectors.joining(", "));
    }

    public void setCompanyContact(String companyContact) {
        this.companyContact = companyContact;

        if(this.companyContact.contains(" Fax:, ")) {
            this.companyContact = this.companyContact.replace(" Fax:, ", " ");
        }

        if(this.companyContact.endsWith(" Email:")) {
            this.companyContact = this.companyContact.replace(", Email:", "");
        }
    }

    public void setCompanyAddress(String companyAddress) {
        this.companyAddress = companyAddress.replace(", , ", ", ");
    }

    public void setEntitlements(String entitlement) {
        for (Entitlement defaultEntitlement : Entitlement.getDefaultEntitlements()) {
            if (!entitlement.contains(defaultEntitlement.getModule().getDisplayName())) {
                entitlement = String.format("%s , %s", entitlement, defaultEntitlement.getModule().getDisplayName());
            }
        }
        this.companyEntitlements = entitlement;
    }

    public void setSubEntitlements(String subEntitlement) {
        this.enabledFeatures = StringUtils.isNotEmpty(subEntitlement) ? subEntitlement : "None";
    }

    public void setParticipantAddOnStatus(String participantAddOnStatus) {
        this.valueBundle = StringUtils.isNotEmpty(participantAddOnStatus) ? participantAddOnStatus : ParticipantAddonStatusType.NOT_ENROLLED.getValue();
    }
}
