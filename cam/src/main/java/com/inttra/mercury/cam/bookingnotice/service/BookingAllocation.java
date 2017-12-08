package com.inttra.mercury.cam.bookingnotice.service;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BookingAllocation {
    private double teu;
    private BookingAllocationStateType state;
}
