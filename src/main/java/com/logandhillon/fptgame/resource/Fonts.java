package com.logandhillon.fptgame.resource;

import com.logandhillon.logangamelib.javafx.FXFontResource;

/**
 * Loads and manages all font families. The constants in this class are font families.
 *
 * @author Logan Dhillon
 */
public class Fonts {
    public static final FXFontResource TREMOLO = new FXFontResource(
            Fonts.class::getResourceAsStream, "tremolo", "tremolo-mono.ttf");

    /**
     * no-op to force the class to load
     */
    public static void init() {}
}
