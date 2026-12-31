package io.github.dejarol.arcgis.spark.connector.core;

import io.github.dejarol.arcgis.spark.connector.core.models.EsriGeometryType;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public class IllegalGeometryColumnException
        extends IllegalArgumentException {

    public IllegalGeometryColumnException(String message) {
        super(message);
    }

    @Contract("_ -> new")
    public static @NotNull IllegalGeometryColumnException forPoints(
            String name
    ) {
        return new IllegalGeometryColumnException(
                String.format(
                        "Column %s cannot be used as geometry column for layers of type %s. " +
                                "The geometry column for this type of layers should be a struct " +
                                "with 'x', 'y' and 'spatialReference' columns",
                        name, EsriGeometryType.POINT.getAPIName()
                )
        );
    }
}
