package io.github.dejarol.arcgis.spark.connector.write.decoding;

import org.jetbrains.annotations.NotNull;

/**
 * TODO
 */
public class InternalRowDecoderBuilderException
        extends IllegalStateException {

    private final InternalRowDecoderErrorCode errorCode;

    public InternalRowDecoderBuilderException(
            @NotNull InternalRowDecoderErrorCode errorCode
    ) {
        super(
                String.format(
                        "Cannot build internal row writer (error code %s, %s). " +
                        "Look at the exception cause for mode details",
                        errorCode.code(), errorCode.label()
                ),
                new IllegalStateException(
                        errorCode.causeMessageSupplier().get()
                )
        );
        this.errorCode = errorCode;
    }

    public InternalRowDecoderErrorCode code() {
        return errorCode;
    }
}
