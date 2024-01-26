package com.inttra.mercury.selfservicereportsengine.reports.sidetail;

import com.inttra.mercury.email.service.EmailSender;
import com.inttra.mercury.email.service.TemplateEmailSender;
import com.inttra.mercury.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ExcelWriter;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.SiDetailDao;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.mapper.SIMapper;
import org.junit.Before;

public class SiDetailTest {
    private SiDetailDao siDetailDao;
    private SiDetailReport siDetailReport;
    private SIMapper mapper;
    private ExcelWriter excelWriter;

    private EmailSender emailSender;

    private BlacklistEmailService blacklistEmailService;

    private TemplateEmailSender templateEmailSender;

    @Before
    public void setUp() throws Exception{

    }
}
