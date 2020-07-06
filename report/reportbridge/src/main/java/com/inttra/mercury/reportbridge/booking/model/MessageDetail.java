package com.inttra.mercury.reportbridge.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class MessageDetail {

    @NonNull
    private String bookingId;

    @NonNull
    private String sequenceNumber;

    @NonNull
    private String s3FileKey;
}
