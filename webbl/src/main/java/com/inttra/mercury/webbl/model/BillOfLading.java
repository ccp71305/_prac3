package com.inttra.mercury.webbl.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BillOfLading {
    @JsonIgnore
    private String blFeedId;
    private String blId;
    private Date archiveDate;
    private Control control;
    private List<String> comments;
    private Document document;
    private Transport transport;
    private LetterOfCredit letterOfCredit;
    private List<Reference> references;
    private List<WebBLTransactionParty> parties;
    private List<Equipment> equipments;
}
