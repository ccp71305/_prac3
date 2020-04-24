package com.inttra.mercury.xlog.model;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import java.util.ArrayList;


public class XlogDetailTest {

  XlogDetail xlogDetail;

  @Before
  public void setUp() throws Exception {
    xlogDetail = XlogDetail.builder().xlog(Xlog.builder().build()).xlogEventList(new ArrayList<>()).build();
  }

  @Test
  public void startEvent() {
    xlogDetail.startEvent(100);
    Assert.assertNotNull(xlogDetail.getCurrentEvent());
    Assert.assertEquals(0, xlogDetail.getXlogEventList().size());
    Assert.assertNotNull(xlogDetail.getCurrentEvent().getStartDate());
  }

  @Test(expected = IllegalStateException.class)
  public void startEventException() {
    xlogDetail.startEvent(100);
    xlogDetail.startEvent(101);
  }

  @Test
  public void endEvent() {
    xlogDetail.startEvent(100);
    xlogDetail.endEvent();
    Assert.assertNotNull(xlogDetail.getCurrentEvent());
    Assert.assertNotNull(xlogDetail.getCurrentEvent().getEndDate());
    Assert.assertEquals(1, xlogDetail.getXlogEventList().size());
  }

  @Test(expected = IllegalStateException.class)
  public void endEventException() {
    xlogDetail.endEvent();
  }
}
