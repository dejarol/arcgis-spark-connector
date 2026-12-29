package io.github.dejarol.arcgis.spark.connector.write.decoding;

import org.json4s.JsonAST.JValue;

import java.io.Serializable;

/**
 * Decodes a Spark internal row value into a JSON value.
 *
 * @since 0.4.0
 */
public interface SparkInternalValueDecoder
        extends Serializable {

    /**
     * Decodes a Spark internal value.
     *
     * @param value Spark internal representation of a column value
     * @return the corresponding JSON value
     * @since 0.4.0
     */
    JValue decode(Object value);
}
