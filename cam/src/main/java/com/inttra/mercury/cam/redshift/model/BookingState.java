package com.inttra.mercury.cam.redshift.model;

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeSourceType;

import static com.inttra.mercury.cam.bookingnotice.service.BookingNoticeSourceType.External;
import static com.inttra.mercury.cam.bookingnotice.service.BookingNoticeSourceType.INTTRA;

public enum BookingState {
    REQUEST(1, "Request"),
    PENDING(2, "Pending"),
    CONFIRM(3, "Confirm"),
    AMEND(4, "Amend"),
    CANCEL(5, "Cancel"),
    DECLINE(6, "Decline"),
    UNKNOWN(-1, "Unknown");

    private final int id;
    private final String code;

    BookingState(int id, String code) {
        this.id = id;
        this.code = code;
    }

    public static BookingState getById(int id) {
        for (BookingState state : values()) {
            if (state.id == id) {
                return state;
            }
        }
        return UNKNOWN;
    }

    public static BookingState getByCode(String code) {
        for (BookingState state : values()) {
            if (state.code.equals(code)) {
                return state;
            }
        }
        return UNKNOWN;
    }

    public static boolean isRequest(BookingNotice bookingNotice) {
        return REQUEST == BookingState.getByCode(bookingNotice.getState());
    }


    public static boolean isTerminatingState(BookingNotice bookingNotice) {
        return BookingState.DECLINE == BookingState.getByCode(bookingNotice.getState()) ||
                BookingState.CANCEL == BookingState.getByCode(bookingNotice.getState());
    }


    public static boolean isExternalSource(BookingNotice bookingNotice) {
        return External == BookingNoticeSourceType.valueOf(bookingNotice.getSource());
    }

    public static boolean isConfirm(BookingNotice bookingNotice) {
        return CONFIRM == BookingState.getByCode(bookingNotice.getState());
    }

    public static boolean isAmend(BookingNotice bookingNotice) {
        return AMEND == BookingState.getByCode(bookingNotice.getState());
    }

    public static boolean isINTTRASource(BookingNotice bookingNotice) {
        return INTTRA == BookingNoticeSourceType.valueOf(bookingNotice.getSource());
    }

    public static boolean isCodeValid(String code) {
        for (BookingState bookingState : BookingState.values()) {
            if (bookingState.getCode().equals(code)) {
                return true;
            }
        }
        return false;
    }

    public int getId() {
        return id;
    }

    public String getCode() {
        return code;
    }
}
