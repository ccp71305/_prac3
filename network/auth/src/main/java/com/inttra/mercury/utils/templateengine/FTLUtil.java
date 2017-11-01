package com.inttra.mercury.utils.templateengine;

import com.inttra.mercury.auth.model.Client;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

@Slf4j
public class FTLUtil {

    private static Configuration cfg;
    private static Template customerCommEmailTemplate;

    public FTLUtil() {
        try {
            cfg = new Configuration(Configuration.VERSION_2_3_26);
            cfg.setClassForTemplateLoading(FTLUtil.class, "templates");
            cfg.setDefaultEncoding("UTF-8");
            cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
            cfg.setLogTemplateExceptions(false);

            customerCommEmailTemplate = cfg.getTemplate("ClientIdSecretMailBody.ftl");
        } catch (IOException e) {
            log.error("Failed Freemarker Initialization", e);
            e.printStackTrace();
        }
    }

    public String prepareCustomerCommEmailMessage(Client client) throws IOException, TemplateException {
        Writer writer = new StringWriter();
        customerCommEmailTemplate.process(client, writer);
        return writer.toString();
    }


}
