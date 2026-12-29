package io.github.dejarol.arcgis.spark.connector.write.decoding;

import org.json4s.JsonAST.JDouble;
import org.json4s.JsonAST.JValue;

/**
 * Decodes Spark doubles into JSON doubles.
 *
 * @since 0.4.0
 */
public class DoubleDecoder
        implements SparkInternalValueDecoder {

    /**
     * Decodes a Spark double into a JSON double.
     *
     * @param value Spark double value
     * @return a JSON double
     * @since 0.4.0
     */
    @Override
    public JValue decode(Object value) {

        double doubleValue = ((Double) value).doubleValue();
        return new JDouble(doubleValue);
    }
}
