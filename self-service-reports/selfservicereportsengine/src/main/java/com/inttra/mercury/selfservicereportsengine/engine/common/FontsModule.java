package com.inttra.mercury.selfservicereportsengine.engine.common;

import com.google.inject.AbstractModule;
import com.inttra.mercury.util.ResourceHelper;
import lombok.extern.slf4j.Slf4j;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

@Slf4j
public class FontsModule extends AbstractModule {

    private final String OPEN_SANS_FONT_FILE_PATH = "fonts/OpenSans-VariableFont.ttf";
    private final String FONT_CONFIG_FILE_PROPERTY = "sun.awt.fontconfig";
    private final String FONTS_TEMP_FOLDER_PREFIX = "fonts_";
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
            //prepFontConfigFile();

            Properties properties = System.getProperties();
            properties.put("sun.java2d.debugfonts", "true");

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
        String fontConfigPropertyFilePath = tempDirectory +  FONTS_PROPERTY_FILE_NAME;
        log.info("Fonts Property File Path: " + fontConfigPropertyFilePath);

        createFontConfigFile(fontConfigPropertyFilePath);

        Properties properties = System.getProperties();
        if(!properties.contains(FONT_CONFIG_FILE_PROPERTY)) {
            properties.put(FONT_CONFIG_FILE_PROPERTY, fontConfigPropertyFilePath);
        }

        properties.put("sun.java2d.debugfonts", "true");
    }

    private void createFontConfigFile(String fontConfigPropertyFilePath) throws IOException {
        File fontPropertyConfig = new File(fontConfigPropertyFilePath);
        if(fontPropertyConfig.createNewFile()) {
            try(FileOutputStream fOs = new FileOutputStream(fontPropertyConfig)) {
                fOs.write(ResourceHelper.getResource(FONTS_CONFIG_RESOURCE_PATH).readAllBytes());
                fOs.flush();
                fOs.close();
            }
            fontPropertyConfig.deleteOnExit();
            log.info("Fonts property file created.");
        }
        else {
            log.info("Fonts property file already exists.");
        }
    }

    private String getTempDirectory() throws IOException {
        Path tmpDir  = Files.createTempDirectory(FONTS_TEMP_FOLDER_PREFIX);
        return tmpDir.toString().endsWith(FILE_SEPARATOR) ? tmpDir.toString() : tmpDir.toString() + FILE_SEPARATOR;
    }


}
