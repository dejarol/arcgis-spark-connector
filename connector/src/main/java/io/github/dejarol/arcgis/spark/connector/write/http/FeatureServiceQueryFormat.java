package io.github.dejarol.arcgis.spark.connector.write.http;

import io.github.dejarol.arcgis.spark.connector.core.EnumWithAPIName;
import org.jetbrains.annotations.Contract;

/**
 * TODO
 */
public enum FeatureServiceQueryFormat implements EnumWithAPIName {

    JSON("JSON"),
    PBF("PBF");

    private final String name;

    /**
     * TODO
     * @param name
     */
    @Contract(pure = true)
    FeatureServiceQueryFormat(String name) {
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
