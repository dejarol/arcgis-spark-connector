package io.github.dejarol.arcgis.spark.connector.write.http;

import io.github.dejarol.arcgis.spark.connector.core.EnumWithAPIName;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * TODO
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
     * TODO
     * @param name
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
