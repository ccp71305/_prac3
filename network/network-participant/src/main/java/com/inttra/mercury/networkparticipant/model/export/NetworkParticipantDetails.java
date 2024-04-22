package com.inttra.mercury.networkparticipant.model.export;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.base.Strings;
import com.inttra.mercury.excel.impl.Column;
import com.inttra.mercury.globalcompany.model.GlobalCompany;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NetworkParticipantDetails {

    @Column(index = 0, header = "Inttra Company ID", columnWidth = 30)
    private String inttraCompanyId;

    @Column(index = 1, header = "Company Name", columnWidth = 40)
    private String companyName;

    @Column(index = 2, header = "Address", columnWidth = 40)
    private String address;

    @Column(index = 3, header = "Contact", columnWidth = 40)
    private String contact;

    @Column(index = 4, header = "Active/Inactive", columnWidth = 20)
    private String status;

    @Column(index = 5, header = "Company's Primary Role", columnWidth = 40)
    private String primaryRole;

    @Column(index = 6, header = "Is Company HeadQuarter?", columnWidth = 40)
    private String isHeadquarter;

    @Column(index = 7, header = "Government Tax ID Number", columnWidth = 40)
    private String governmentTaxID;

    @Column(index = 8, header = "Global Parent Company Name/ID", columnWidth = 40)
    private String globalParentCompany;

    @Column(index = 9, header = "Parent Company Name/ID", columnWidth = 40)
    private String parentCompany;

    @Column(index = 10, header = "Global Company Name/ID", columnWidth = 40)
    private String globalCompany;

    @Column(index = 11, header = "Entitlements", columnWidth = 30)
    private String Entitlements;

    @Column(index = 12, header = "Logistics Visibility", columnWidth = 30)
    private String logisticsVisibility;

    @JsonIgnore
    public static NetworkParticipantDetailsBuilder buildWithNetworkParticipant(NetworkParticipant np, List<Entitlement> entitlements) {
        return NetworkParticipantDetails.builder()
                .inttraCompanyId(np.getInttraCompanyId().toString())
                .companyName(np.getName())
                .address(np.getPrimaryAddress().toString())
                .contact(np.getContact().toString())
                .status(np.getStatus())
                .primaryRole(np.getNetworkFunction().toString())
                .isHeadquarter(np.isHeadquarter() ? "Yes" : "No")
                .governmentTaxID(np.getIdentifier().stream()
                        .filter(item -> item.getType().equals(NetworkParticipantIdentifierType.governmentTaxId))
                        .map(item -> item.getValue())
                        .findFirst()
                        .orElse(null))
                .globalParentCompany(getCompanyNameId(np.getGlobalParentCompany()))
                .parentCompany(getCompanyNameId(np.getParentCompany()))
                .globalCompany(getGlobalCompanyNameId(np.getGlobalCompany()))
                .Entitlements(entitlements.stream()
                        .map(item -> item.getModule().name())
                        .collect(Collectors.joining(", ")))
                .logisticsVisibility("");
    }

    private static String getCompanyNameId(NetworkParticipant np) {
        if (null != np) {
            return np.getName() + " (" + np.getInttraCompanyId() + ")";
        }
        return "";
    }

    private static String getGlobalCompanyNameId(GlobalCompany globalCompany) {
        if (null != globalCompany) {
            return globalCompany.getGlobalCompanyName() + " (" + globalCompany.getId() + ")";
        }
        return "";
    }

}
