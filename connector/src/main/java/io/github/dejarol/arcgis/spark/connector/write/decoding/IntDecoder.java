package io.github.dejarol.arcgis.spark.connector.write.decoding;

import org.json4s.JsonAST.JInt;
import org.json4s.JsonAST.JValue;
import scala.math.BigInt;

/**
 * Decodes Spark integers into JSON integers.
 *
 * @since 0.4.0
 */
public class IntDecoder
        implements SparkInternalValueDecoder {

    /**
     * Decodes a Spark integer into a JSON integer.
     *
     * @param value Spark integer value
     * @return a JSON integer
     * @since 0.4.0
     */
    @Override
    public JValue decode(Object value) {

        int intValue = ((Integer) value).intValue();
        return new JInt(BigInt.apply(intValue));
    }
}
