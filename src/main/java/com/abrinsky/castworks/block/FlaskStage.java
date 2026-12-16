package com.abrinsky.castworks.block;

import net.minecraft.util.StringRepresentable;

/**
 * Visual and functional lifecycle stages of a Sand Flask.
 */
public enum FlaskStage implements StringRepresentable {
    EMPTY("empty"),
    SAND_FILLED("sand_filled"),
    STAMPED("stamped"),
    MOLTEN("molten"),
    COOLED("cooled");

    private final String serializedName;

    FlaskStage(String serializedName) {
        this.serializedName = serializedName;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }
}
