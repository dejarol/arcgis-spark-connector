package io.github.dejarol.arcgis.spark.connector.write.decoding;

import org.json4s.JsonAST.JLong;
import org.json4s.JsonAST.JValue;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

/**
 * Decodes Spark timestamps into JSON epoch milliseconds.
 *
 * @since 0.4.0
 */
public class TimestampDecoder
        implements SparkInternalValueDecoder {

    /**
     * Decodes a Spark timestamp, stored as microseconds since the Unix epoch, into JSON epoch milliseconds.
     *
     * @param value Spark timestamp as microseconds since the Unix epoch
     * @return a JSON long with the corresponding instant in milliseconds
     * @since 0.4.0
     */
    @Override
    public JValue decode(Object value) {

        long microseconds = ((Long) value).longValue();
        OffsetDateTime offsetDT = Instant.EPOCH
                .plus(microseconds, ChronoUnit.MICROS)
                .atOffset(ZoneOffset.UTC);

        return new JLong(offsetDT.toInstant().toEpochMilli());
    }
}
