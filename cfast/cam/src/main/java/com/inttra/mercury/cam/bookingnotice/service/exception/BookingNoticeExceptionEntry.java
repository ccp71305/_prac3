package com.inttra.mercury.cam.bookingnotice.service.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.customer.model.CustomerUnit;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingNoticeExceptionEntry {
    private String uniqueId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private LocalDateTime received;
    private List<String> errors;
    private String freightForwarderReferenceNumber;
    private CarrierDto carrier;
    private String contractNumber;
    private Seaport portOfLoad;
    private Seaport portOfDischarge;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private LocalDateTime sailDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private LocalDateTime lastProcessed;
    private CustomerUnit customer;
    private List<BookingNoticeHistory> history;
}
