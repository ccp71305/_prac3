package com.inttra.mercury.cam.bookingnotice.report;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.bookingnotice.commands.ViewRecovery;
import com.inttra.mercury.cam.bookingnotice.mappers.ContainerToRichContainerMapper;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.RichContainer;
import com.inttra.mercury.cam.bookingnotice.service.ContainerCalculator;

import java.util.List;
import java.util.stream.Collectors;

@Singleton
public class BookingNoticeToReportItemMapper {
    private final ViewRecovery viewRecovery;
    private final ContainerToRichContainerMapper containerToRichContainerMapper;
    private final ContainerCalculator containerCalculator;

    @Inject
    public BookingNoticeToReportItemMapper(ViewRecovery viewRecovery, ContainerToRichContainerMapper containerToRichContainerMapper, ContainerCalculator containerCalculator) {
        this.viewRecovery = viewRecovery;
        this.containerToRichContainerMapper = containerToRichContainerMapper;
        this.containerCalculator = containerCalculator;
    }

    public ReportItem toReportItem(BookingNotice bookingNotice) {
        ReportItem reportItem = new ReportItem(bookingNotice);
        viewRecovery.recover(bookingNotice, () -> reportItem);
        if (bookingNotice.getContainers() != null) {
            reportItem.setTotalTeu(containerCalculator.getTotalTeuQuantity(bookingNotice.getContainers()));
            List<RichContainer> richContainers = bookingNotice.getContainers().stream()
                    .map(containerToRichContainerMapper::toRich)
                    .collect(Collectors.toList());
            reportItem.setContainerList(richContainers);
        }
        return reportItem;
    }
}
