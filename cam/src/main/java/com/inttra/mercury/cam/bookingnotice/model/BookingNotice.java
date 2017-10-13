package com.inttra.mercury.cam.bookingNotice.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingNotice {
    private String state;
    private Carrier carrier;
    private List<Party> parties;
    private FirstMainCarriage firstMainCarriage;
    private LastMainCarriage lastMainCarriage;
    private List<Container> containers;
    private List<Reference> references;
}
