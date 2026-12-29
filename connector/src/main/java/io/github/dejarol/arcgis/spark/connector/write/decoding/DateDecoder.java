package io.github.dejarol.arcgis.spark.connector.write.decoding;

import org.json4s.JsonAST.JLong;
import org.json4s.JsonAST.JValue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Decodes Spark dates into JSON epoch milliseconds at UTC midnight.
 *
 * @since 0.4.0
 */
public class DateDecoder
        implements SparkInternalValueDecoder {

    /**
     * Decodes a Spark date, stored as days since the Unix epoch, into JSON epoch milliseconds.
     *
     * @param value Spark date as days since the Unix epoch
     * @return a JSON long with the UTC midnight instant in milliseconds
     * @since 0.4.0
     */
    @Override
    public JValue decode(Object value) {

        int epochDay = ((Integer) value).intValue();
        OffsetDateTime offsetDT = LocalDate.ofEpochDay(epochDay)
                .atTime(LocalTime.MIDNIGHT)
                .atOffset(ZoneOffset.UTC);

        return new JLong(offsetDT.toInstant().toEpochMilli());
    }
}
