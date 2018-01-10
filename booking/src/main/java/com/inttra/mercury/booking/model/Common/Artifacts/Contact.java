package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;


@Data
@NoArgsConstructor
@DynamoDBDocument
public class Contact {

    @NotNull
    @Size(max = 35)
    private String name;

    @NotNull
    private ContactType contactType;

    private List<String> phones = new ArrayList<String>();

    private List<String> faxes = new ArrayList<String>();

    private List<String> emails = new ArrayList<String>();

    public void addPhone(String phone) {
        if (this.phones == null) {
            this.phones = new ArrayList<String>();
        }
        phones.add(phone);
    }

    public void addFax(String fax) {
        if (this.faxes == null) {
            this.faxes = new ArrayList<String>();
        }
        faxes.add(fax);
    }

    public void addEmail(String email) {
        if (emails == null) {
            this.emails = new ArrayList<String>();
        }
        emails.add(email);
    }
}
