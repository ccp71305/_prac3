package com.inttra.mercury.booking.util;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

public class TaskIdTimerTest {

  private TaskIdTimer taskIdTimer;
  private TaskIdCheck taskIdCheck;
  @Before
  public void setUp() {
    taskIdCheck = Mockito.mock(TaskIdCheck.class);
  }

  @Test
    public void startTimer() {
      taskIdTimer = new TaskIdTimer(taskIdCheck);
    System.out.println("Task Id has been reset: "+ taskIdCheck.randomId);
  }
}