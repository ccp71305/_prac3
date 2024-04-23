package com.inttra.mercury.networkparticipant.model.export;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.base.Strings;
import com.inttra.mercury.excel.impl.Column;
import com.inttra.mercury.globalcompany.model.GlobalCompany;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.Contact;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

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
    private String headquarter;

    @Column(index = 7, header = "Government Tax ID Number", columnWidth = 40)
    private String governmentTaxID;

    @Column(index = 8, header = "Global Parent Company Name/ID", columnWidth = 40)
    private String globalParentCompanyNameId;

    @Column(index = 9, header = "Parent Company Name/ID", columnWidth = 40)
    private String parentCompanyNameId;

    @Column(index = 10, header = "Global Company Name/ID", columnWidth = 40)
    private String globalCompanyNameId;

    @Column(index = 11, header = "Entitlements", columnWidth = 60)
    private String Entitlements;

    @Column(index = 12, header = "Logistics Visibility", columnWidth = 30)
    private String logisticsVisibility;

    @Column(index = 13, header = "Created Date", columnWidth = 40)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDateUtc;

    @Column(index = 14, header = "Created By", columnWidth = 40)
    private String createdBy;

    @Column(index = 15, header = "Last Modified Date", columnWidth = 40)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    @Column(index = 16, header = "Last Modified By", columnWidth = 40)
    private String lastModifiedBy;

    //private boolean headquarter;
    private List<Identifier<NetworkParticipantIdentifierType>> identifier;
    private List<NetworkFunction> networkFunction;
    private List<Address> address;
    private Contact contact;

    public void setHeadquarter(boolean headquarter) {
        this.headquarter = headquarter ? "Yes" : "No";
    }

    public void setIdentifier(List<Identifier<NetworkParticipantIdentifierType>> identifier) {
        this.governmentTaxID = identifier.stream()
                .filter(item -> item.getType().equals(NetworkParticipantIdentifierType.governmentTaxId))
                .map(item -> item.getValue())
                .findFirst()
                .orElse(null);
    }

    public void setNetworkFunction(List<NetworkFunction> networkFunction) {
        this.primaryRole = networkFunction.stream()
                .map(item -> item.getFunctionCode().getDisplayValue())
                .collect(Collectors.joining(", "));
    }

    public void setAddress(List<Address> address) {
        this.companyAddress = (this.address != null && !this.address.isEmpty()) ? address.get(0).toString() : "";
    }

    public void setContact(Contact contact) {
        this.companyContact = contact.toString();
    }

    public void setGlobalCompany(GlobalCompany globalCompany) {
        this.globalCompanyNameId = (null != globalCompany) ?
                globalCompany.getGlobalCompanyName() + " (" + globalCompany.getId() + ")" : "";
    }

    public void setGlobalParentCompany(NetworkParticipant globalParentCompany) {
        this.globalParentCompanyNameId = (null != globalParentCompany) ?
                globalParentCompany.getName() + " (" + globalParentCompany.getInttraCompanyId() + ")" : "";
    }

    public void setParentCompany(NetworkParticipant parentCompany) {
        this.parentCompanyNameId = (null != parentCompany) ?
                parentCompany.getName() + " (" + parentCompany.getInttraCompanyId() + ")" : "";
    }

    private GlobalCompany globalCompany;
    private NetworkParticipant globalParentCompany;
    private NetworkParticipant parentCompany;


    public void assignEntitlements(List<Entitlement> entitlements) {
        this.setEntitlements(entitlements.stream()
                .map(item -> item.getModule().name())
                .collect(Collectors.joining(", ")));
    }

    public void assignLogisticsVisibility(List<Entitlement> entitlements) {
        Entitlement containerEventEntitlement = entitlements.stream()
                                                .filter(item -> item.getModule().equals(ModuleType.ContainerEvent))
                                                .findFirst()
                                                .orElse(null);

        if (null != containerEventEntitlement && containerEventEntitlement.getSubModules().size() > 0) {
            String logisticsVisibility = containerEventEntitlement.getSubModules().stream()
                                    .filter(item -> item.getSubModule().equals("PremiumVisibility"))
                                    .map(item -> item.getSubModule())
                                    .findFirst()
                                    .orElse(null);
            if (!Strings.isNullOrEmpty(logisticsVisibility)) {
                this.setLogisticsVisibility("Enabled");
                return;
            }
        }
        this.setLogisticsVisibility("Disabled");
    }
}
