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
public class TemplateEngine {

    private static Configuration cfg;
    private static Template clientResetPwdTemplate;
    private static Template customerCommEmailTemplate;


    public TemplateEngine() {
        try {
            cfg = new Configuration(Configuration.VERSION_2_3_26);
            cfg.setClassForTemplateLoading(TemplateEngine.class, "templates");
            cfg.setDefaultEncoding("UTF-8");
            cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
            cfg.setLogTemplateExceptions(false);

            customerCommEmailTemplate = cfg.getTemplate("ClientIdSecretMailBody.ftl");
            clientResetPwdTemplate = cfg.getTemplate("ClientResetPwdMailBody.ftl");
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

    public String prepareClientPwdResetEmail(Client client) throws IOException, TemplateException {
        Writer writer = new StringWriter();
        clientResetPwdTemplate.process(client, writer);
        return writer.toString();
    }


}
