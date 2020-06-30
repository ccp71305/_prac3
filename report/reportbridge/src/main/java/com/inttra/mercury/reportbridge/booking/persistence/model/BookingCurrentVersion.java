package com.inttra.mercury.reportbridge.booking.persistence.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BookingCurrentVersion {
    private long id;
    private String bookingId;
    private OffsetDateTime partitionDate;
    private OffsetDateTime createdDate;
    private long firstVersionId;
    private OffsetDateTime firstVersionDate;
    private long lastVersionId;
    private OffsetDateTime lastVersionDate;
    private String lastStatus;
}
