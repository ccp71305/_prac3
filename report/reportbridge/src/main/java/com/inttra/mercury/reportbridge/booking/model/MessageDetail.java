package com.inttra.mercury.reportbridge.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@AllArgsConstructor
@NoArgsConstructor
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MessageDetail {

    @NonNull
    private String bookingId;

    @NonNull
    private String sequenceNumber;

    @NonNull
    private boolean coreBooking;

    @NonNull
    private boolean nonInttraBooking;

    @NonNull
    private String s3BucketName;

    @NonNull
    private String s3FileKey;
}
