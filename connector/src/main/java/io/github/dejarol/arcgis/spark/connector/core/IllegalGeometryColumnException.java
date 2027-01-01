package io.github.dejarol.arcgis.spark.connector.core;

import io.github.dejarol.arcgis.spark.connector.core.models.EsriGeometryType;
import org.apache.spark.sql.types.DataTypes;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * Indicates that a Spark column cannot be used as an ArcGIS geometry or coordinate field.
 *
 * @since 0.4.0
 */
public class IllegalGeometryColumnException
        extends IllegalArgumentException {

    /**
     * Creates an exception with the given message.
     *
     * @param message explanation of why the column is not eligible
     * @since 0.4.0
     */
    public IllegalGeometryColumnException(String message) {
        super(message);
    }

    /**
     * Creates an exception for a field that cannot serve as a point geometry column.
     *
     * @param name name of the ineligible field
     * @return an exception describing the expected point geometry struct
     * @since 0.4.0
     */
    @Contract("_ -> new")
    public static @NotNull IllegalGeometryColumnException forNonEligiblePointGeometryColumn(
            @NotNull String name
    ) {
        return new IllegalGeometryColumnException(
                String.format(
                        "Field '%s' cannot be used as geometry column for layers of type %s. " +
                                "The geometry column for this type of layers should be a struct " +
                                "with 'x', 'y' and 'spatialReference' columns",
                        name, EsriGeometryType.POINT.getAPIName()
                )
        );
    }

    /**
     * Creates an exception for a field that cannot serve as an x or y coordinate column.
     *
     * @param name name of the ineligible field
     * @return an exception describing the expected double coordinate field
     * @since 0.4.0
     */
    @Contract("_ -> new")
    public static @NotNull IllegalGeometryColumnException forNonEligibleXYColumn(
            @NotNull String name
    ) {

        return new IllegalGeometryColumnException(
                String.format(
                        "Field '%s' is not eligible for defining x or y coordinates. " +
                                "The field does not exist or its datatype is not a %s",
                        name, DataTypes.DoubleType
                )
        );
    }
}
