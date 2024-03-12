package com.inttra.mercury.webbl.elasticsearch.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BLSearchResult{
      List<String> companiesWithAccess;
      List<String> blReferenceNumbers;
      List<String> carrierBookingNumbers;
      String carrierId;
      @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
      Date lastModifiedDateUtc;
      @JsonProperty("siId")
      String id;
}
