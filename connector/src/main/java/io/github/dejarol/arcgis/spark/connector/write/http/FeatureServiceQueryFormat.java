package io.github.dejarol.arcgis.spark.connector.write.http;

import io.github.dejarol.arcgis.spark.connector.core.EnumWithAPIName;
import org.jetbrains.annotations.Contract;

/**
 * Query formats supported by an ArcGIS feature service.
 *
 * @since 0.4.0
 */
public enum FeatureServiceQueryFormat implements EnumWithAPIName {

    JSON("JSON"),
    PBF("PBF");

    private final String name;

    /**
     * Associates this query format with its ArcGIS REST API name.
     *
     * @param name name used by the ArcGIS REST API
     * @since 0.4.0
     */
    @Contract(pure = true)
    FeatureServiceQueryFormat(String name) {
        this.name = name;
    }

    /**
     * Returns the ArcGIS REST API name of this query format.
     *
     * @return the API name
     * @since 0.4.0
     */
    @Contract(pure = true)
    @Override
    public String getAPIName() {
        return name;
    }
}
