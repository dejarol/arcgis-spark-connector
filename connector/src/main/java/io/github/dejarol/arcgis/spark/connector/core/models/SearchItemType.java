package io.github.dejarol.arcgis.spark.connector.core.models;

import io.github.dejarol.arcgis.spark.connector.core.EnumWithAPIName;
import org.jetbrains.annotations.Contract;

/**
 * TODO
 */
public enum SearchItemType
        implements EnumWithAPIName {

    FEATURE_SERVICE("Feature Service"),
    FEATURE_LAYER("Feature Layer");

    private final String name;

    /**
     * TODO
     * @param name
     */
    @Contract(pure = true)
    SearchItemType(String name) {
        this.name = name;
    }

    /** TODO
     * @return
     */
    @Contract(pure = true)
    @Override
    public String getAPIName() {
        return name;
    }
}
