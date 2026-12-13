package io.github.dejarol.arcgis.spark.connector.core.models;

import io.github.dejarol.arcgis.spark.connector.core.EnumWithAPIName;
import org.jetbrains.annotations.Contract;

/**
 * ArcGIS item types used to identify feature services and feature layers.
 *
 * @since 0.4.0
 */
public enum SearchItemType
        implements EnumWithAPIName {

    /** A feature service. */
    FEATURE_SERVICE("Feature Service"),
    /** An individual feature layer. */
    FEATURE_LAYER("Feature Layer");

    private final String name;

    /**
     * Associates this item type with its ArcGIS REST API name.
     *
     * @param name name used by the ArcGIS REST API
     * @since 0.4.0
     */
    @Contract(pure = true)
    SearchItemType(String name) {
        this.name = name;
    }

    /**
     * Returns the ArcGIS REST API name of this item type.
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
