package com.inttra.mercury.booking.outbound.model;

import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class SubscriptionParty {
    private PartyRole partyRole;
    private Integer inttraCompanyId;
    private List<String> pushNotificationEmailAddressList;

    public boolean hasEmailAddresses(){
        return pushNotificationEmailAddressList != null && !pushNotificationEmailAddressList.isEmpty();
    }
}


