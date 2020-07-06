package com.inttra.mercury.booking.lambda;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ReportBridgeMessage {

    @NonNull
    private String bookingId;

    @NonNull
    private String sequenceNumber;

    @NonNull
    private String s3FileKey;
}
