package com.inttra.mercury.visibility.service;


import com.google.common.collect.Lists;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.visibility.model.external.Container;
import com.inttra.mercury.visibility.model.Date;
import com.inttra.mercury.visibility.model.external.ContainerTrackingEventMessage;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class ContainerSorTest {

    @Test
    public void sortNullEventDates() throws Exception {

        // null date
        ContainerTrackingEventMessage m1 = new ContainerTrackingEventMessage();
        m1.setEventTypeCode("I");
        m1.setEventDateTime(null);
        List l1=Arrays.asList(m1);
        Container c1 = new Container(l1);

        // null date value
        ContainerTrackingEventMessage m2 = new ContainerTrackingEventMessage();
        m2.setEventTypeCode("I");
        m2.setEventDateTime(new Date(null, null));
        List l2=Arrays.asList(m2);
        Container c2 = new Container(l2);

        // 20200101 date value
        ContainerTrackingEventMessage m3 = new ContainerTrackingEventMessage();
        m3.setEventTypeCode("I");
        m3.setEventDateTime(new Date("202001010000", null));
        List l3=Arrays.asList(m3);
        Container c3 = new Container(l3);

        // 20200102 date value
        ContainerTrackingEventMessage m4 = new ContainerTrackingEventMessage();
        m4.setEventTypeCode("I");
        m4.setEventDateTime(new Date("202001020000", null));
        List l4=Arrays.asList(m4);
        Container c4 = new Container(l4);

        // Sort a ramdom order date containers
        List<Container> containers = CollectionSupport.list(c4, c1, c3, c2);
        Collections.sort(containers);

        // as expected
        Assert.assertEquals(c1.getLatestEventDateTime(), containers.get(0).getLatestEventDateTime());
        Assert.assertEquals(c2.getLatestEventDateTime(), containers.get(1).getLatestEventDateTime());
        Assert.assertEquals(c3.getLatestEventDateTime(), containers.get(2).getLatestEventDateTime());
        Assert.assertEquals(c4.getLatestEventDateTime(), containers.get(3).getLatestEventDateTime());

    }
}
