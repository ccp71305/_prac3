package com.inttra.mercury.blfeed.model.types;

public enum State {
    AdvanceNotificationDraft_1(1),
    Cancellation(6),
    Replace(7),
    FinalTransmission(8),
    AdvanceNotificationDraft(9);

    private final int type;

    State(int type) {
        this.type = type;
    }

    public static State fromValue(int v) {
        for (State state : State.values()) {
            if (state.type == v) {
                return state;
            }
        }
        throw new IllegalArgumentException();
    }
}
