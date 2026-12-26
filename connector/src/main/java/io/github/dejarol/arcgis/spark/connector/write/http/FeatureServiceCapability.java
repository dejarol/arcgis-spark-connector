package io.github.dejarol.arcgis.spark.connector.write.http;

import io.github.dejarol.arcgis.spark.connector.core.EnumWithAPIName;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * Capabilities that can be enabled on an ArcGIS feature service.
 *
 * @since 0.4.0
 */
public enum FeatureServiceCapability
        implements EnumWithAPIName {

    CREATE("Create"),
    DELETE("Delete"),
    QUERY("Query"),
    UPDATE("Update"),
    EDITING("Editing");

    private final String name;

    /**
     * Associates this capability with its ArcGIS REST API name.
     *
     * @param name name used by the ArcGIS REST API
     * @since 0.4.0
     */
    @Contract(pure = true)
    FeatureServiceCapability(
            String name
    ) {
        this.name = name;
    }

    @Contract(pure = true)
    @Override
    public @NotNull String getAPIName() {
        return name;
    }
}
