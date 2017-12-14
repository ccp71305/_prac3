package com.inttra.mercury.booking.model;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public enum BookingAction {
  REQUEST(false),
  CONFIRM(true),
  AMEND(false),
  DECLINE(true),
  CANCEL(false),
  ACKNOWLEDGE(true),
  REPLACE(true);

  private boolean carrierAction;

  public boolean isCarrierAction() {
    return carrierAction;
  }

  private BookingAction(boolean carrierAction) {
    this.carrierAction = carrierAction;
  }

  public static final Set<BookingAction> CARRIER_ACTIONS =
      Arrays.stream(values()).filter(x -> x.isCarrierAction()).collect(Collectors.toSet());
}
