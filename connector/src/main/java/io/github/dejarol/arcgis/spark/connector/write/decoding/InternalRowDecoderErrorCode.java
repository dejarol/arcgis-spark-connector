package io.github.dejarol.arcgis.spark.connector.write.decoding;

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
                causeMessageSupplier.equals(that.causeMessageSupplier);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(code, label, causeMessageSupplier);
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
}
