package com.inttra.mercury.xlog.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;


public class XlogDetailTest {

  XlogDetail xlogDetail;

  @BeforeEach
  public void setUp() throws Exception {
    xlogDetail = XlogDetail.builder().xlog(Xlog.builder().build()).xlogEventList(new ArrayList<>()).build();
  }

  @Test
  public void startEvent() {
    xlogDetail.startEvent(100);
    Assertions.assertNotNull(xlogDetail.getCurrentEvent());
    Assertions.assertEquals(0, xlogDetail.getXlogEventList().size());
    Assertions.assertNotNull(xlogDetail.getCurrentEvent().getStartDate());
  }

  @Test
  public void startEventException() {
    Assertions.assertThrows(IllegalStateException.class, () -> {
      xlogDetail.startEvent(100);
      xlogDetail.startEvent(101);
    });
  }

  @Test
  public void endEvent() {
    xlogDetail.startEvent(100);
    xlogDetail.endEvent();
    Assertions.assertNotNull(xlogDetail.getCurrentEvent());
    Assertions.assertNotNull(xlogDetail.getCurrentEvent().getEndDate());
    Assertions.assertEquals(1, xlogDetail.getXlogEventList().size());
  }

  @Test
  public void endEventException() {
    Assertions.assertThrows(IllegalStateException.class, () -> {
      xlogDetail.endEvent();
    });
  }
}
