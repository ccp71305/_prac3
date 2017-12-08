package com.inttra.mercury.cam.redshift.model;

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
