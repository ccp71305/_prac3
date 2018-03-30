package com.inttra.mercury.cam.bookingnotice.model;

import com.inttra.mercury.cam.bookingnotice.service.BookingAllocationStateType;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BookingProjection {
    private int teu;
    private BookingAllocationStateType state;
}
