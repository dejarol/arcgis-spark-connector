package io.github.dejarol.arcgis.spark.connector.write.decoding;

import io.github.dejarol.arcgis.spark.connector.core.models.EsriGeometryType;
import org.apache.spark.sql.types.DataTypes;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * TODO
 */
public class InternalRowDecoderErrorCode {

    private final String code;
    private final String label;
    private final Supplier<String> causeMessageSupplier;

    public InternalRowDecoderErrorCode(
            @NotNull String code,
            @NotNull String label,
            @NotNull Supplier<String> causeMessageSupplier
    ) {

        this.code = code;
        this.label = label;
        this.causeMessageSupplier = causeMessageSupplier;
    }

    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof InternalRowDecoderErrorCode)) return false;

        InternalRowDecoderErrorCode that = (InternalRowDecoderErrorCode) o;
        return code.equals(that.code) &&
                label.equals(that.label) &&
                causeMessageSupplier.get().equals(that.causeMessageSupplier.get());
    }

    @Override
    public final int hashCode() {
        return Objects.hash(code, label, causeMessageSupplier.get());
    }

    public String code() {
        return code;
    }

    public String label() {
        return label;
    }

    public Supplier<String> causeMessageSupplier() {
        return causeMessageSupplier;
    }

    @Contract(" -> new")
    static @NotNull InternalRowDecoderErrorCode forNoFeatureLayerFieldMatchedByName() {

        return new InternalRowDecoderErrorCode(
                "EC_001",
                "NO_FEATURE_LAYER_FIELD_MATCHED_BY_NAME",
                () -> "None of the layer fields could be matched by name to any DataFrame field. " +
                        "At least 1 layer field should match a DataFrame field by name"
        );
    }

    @Contract(value = " -> new", pure = true)
    static @NotNull InternalRowDecoderErrorCode forNoFeatureLayerFieldMatchedByNameAndType() {

        return new InternalRowDecoderErrorCode(
                "EC_002",
                "NO_FEATURE_LAYER_FIELD_MATCHED_BY_NAME_AND_TYPE",
                () -> "None of the layer fields could be fully matched to any DataFrame field. " +
                        "At least 1 layer field should fully match with 1 DataFrame field " +
                        "(i.e. it should match by name with 1 DataFrame field that has a compatible Spark datatype)"
        );
    }

    @Contract(value = "_ -> new", pure = true)
    static @NotNull InternalRowDecoderErrorCode forNonExistingGeometryColumn(
            String columnName
    ) {

        return new InternalRowDecoderErrorCode(
                "EC_003",
                "GEOMETRY_COLUMN_DOES_NOT_EXIST",
                () -> "Configured geometry column '" + columnName + "' does not exist"
        );
    }

    @Contract(value = "_ -> new", pure = true)
    static @NotNull InternalRowDecoderErrorCode forInvalidPointGeometryColumn(
            String columnName
    ) {

        return new InternalRowDecoderErrorCode(
                "EC_003",
                "GEOMETRY_COLUMN_NON_ELIGIBLE_FOR_POINT_LAYER",
                () -> String.format(
                        "Field '%s' cannot be used as geometry column for layers of type '%s'. " +
                        "The geometry column for this type of layers should be a struct " +
                        "with 'x', 'y' and 'spatialReference' columns",
                columnName, EsriGeometryType.POINT.getAPIName()
                )
        );
    }

    @Contract(value = "_ -> new", pure = true)
    static @NotNull InternalRowDecoderErrorCode forNonEligibleXYColumn(
            String name
    ) {

        return new InternalRowDecoderErrorCode(
                "EC_004",
                "",
                () -> String.format(
                        "Field '%s' is not eligible for defining x or y coordinates. " +
                                "The field does not exist or its datatype is not a %s",
                        name, DataTypes.DoubleType
                )
        );
    }
}
