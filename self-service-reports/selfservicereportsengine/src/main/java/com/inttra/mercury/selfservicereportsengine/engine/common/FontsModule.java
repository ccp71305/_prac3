package com.inttra.mercury.selfservicereportsengine.engine.common;

import com.google.inject.AbstractModule;
import com.inttra.mercury.util.ResourceHelper;
import lombok.extern.slf4j.Slf4j;

import java.awt.*;

@Slf4j
public class FontsModule extends AbstractModule {

    private final String OPEN_SANS_FONT_FILE_PATH = "fonts/OpenSans-VariableFont.ttf";
    /**
     * Configures a {@link Binder} via the exposed methods.
     */
    @Override
    protected void configure() {
       configureCustomFonts();
    }

    public void configureCustomFonts() {
        try {
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(Font.createFont(Font.TRUETYPE_FONT, ResourceHelper.getResource(OPEN_SANS_FONT_FILE_PATH)));

            for (Font availableFont : ge.getAllFonts()) {
                log.info("Available Font:" + availableFont.getFamily());
            }
        }
        catch (Exception ex) {
            throw new RuntimeException("Error While Registering Fonts", ex);
        }
    }
}
