package com.inttra.mercury.selfservicereportsengine.engine.common;

import com.google.inject.AbstractModule;
import com.inttra.mercury.util.ResourceHelper;
import lombok.extern.slf4j.Slf4j;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.util.Properties;

@Slf4j
public class FontsModule extends AbstractModule {

    private final String OPEN_SANS_FONT_FILE_PATH = "fonts/OpenSans-VariableFont.ttf";
    private final String FONT_CONFIG_FILE_PROPERTY = "sun.awt.fontconfig";
    private final String FONTS_TEMP_FOLDER = "FONTS";
    private final String FONTS_CONFIG_RESOURCE_PATH = "fonts/fontconfig.properties";
    private final String JAVA_IO_TMPDIR = "java.io.tmpdir";
    private final String FILE_SEPARATOR = FileSystems.getDefault().getSeparator();
    private final String FONTS_PROPERTY_FILE_NAME = "fontconfig.properties";

    @Override
    protected void configure() {
       configureCustomFonts();
    }

    public void configureCustomFonts() {
        try {
            prepFontConfigFile();
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(Font.createFont(Font.TRUETYPE_FONT, ResourceHelper.getResource(OPEN_SANS_FONT_FILE_PATH)));

            for (Font availableFont : ge.getAllFonts()) {
                log.info("Available Font:" + availableFont.getFamily());
            }
        }
        catch (Exception ex) {
            log.error("Error While Registering custom fonts", ex);
            throw new RuntimeException("Error While Registering Fonts", ex);
        }
    }

    private void prepFontConfigFile() throws IOException {
        String tempDirectory = getTempDirectory();
        String fontConfigPropertyFilePath = tempDirectory + FONTS_TEMP_FOLDER + FILE_SEPARATOR + FONTS_PROPERTY_FILE_NAME;
        log.info("Fonts Property File Path: " + fontConfigPropertyFilePath);

        createFontConfigFile(fontConfigPropertyFilePath);

        Properties properties = System.getProperties();
        if(!properties.contains(FONT_CONFIG_FILE_PROPERTY)) {
            properties.put(FONT_CONFIG_FILE_PROPERTY, fontConfigPropertyFilePath);
        }
    }

    private void createFontConfigFile(String fontConfigPropertyFilePath) throws IOException {
        File fontPropertyConfig = new File(fontConfigPropertyFilePath);
        if(fontPropertyConfig.createNewFile()) {
            try(FileOutputStream fOs = new FileOutputStream(fontPropertyConfig)) {
                fOs.write(ResourceHelper.getResource(FONTS_CONFIG_RESOURCE_PATH).readAllBytes());
                fOs.flush();
                fOs.close();
            }
            log.info("Fonts property file created.");
        }
        else {
            log.info("Fonts property file already exists.");
        }
    }

    private String getTempDirectory() throws IOException {
        String tmpDir = System.getProperty(JAVA_IO_TMPDIR);
        if (tmpDir == null) {
            throw new IOException("Systems temporary directory not defined - set the -D"+JAVA_IO_TMPDIR+" jvm property!");
        }
        return tmpDir.endsWith(FILE_SEPARATOR) ? tmpDir : tmpDir + FILE_SEPARATOR;
    }


}
