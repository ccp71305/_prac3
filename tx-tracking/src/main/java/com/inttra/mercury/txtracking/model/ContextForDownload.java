package com.inttra.mercury.txtracking.model;

import lombok.Getter;

public enum ContextForDownload {
  requestBooking("Request Booking"),
  confirmBooking("Confirm Booking"),
  containerEvent("Container Event");

  @Getter
  private String context;

  ContextForDownload(String context) {
    this.context = context;
  }
}
