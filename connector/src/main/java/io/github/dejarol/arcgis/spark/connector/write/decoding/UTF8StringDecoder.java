package io.github.dejarol.arcgis.spark.connector.write.decoding;

import org.apache.spark.unsafe.types.UTF8String;
import org.json4s.JsonAST.JString;
import org.json4s.JsonAST.JValue;

import java.nio.charset.StandardCharsets;

/**
 * Decodes Spark UTF-8 strings into JSON strings.
 *
 * @since 0.4.0
 */
public class UTF8StringDecoder
        implements SparkInternalValueDecoder {

    /**
     * Decodes a Spark {@link UTF8String} into a JSON string.
     *
     * @param value Spark UTF-8 string
     * @return a JSON string with the decoded text
     * @since 0.4.0
     */
    @Override
    public JValue decode(Object value) {

        UTF8String utf8String = (UTF8String) value;
        return new JString(
                new String(utf8String.getBytes(), StandardCharsets.UTF_8)
        );
    }
}
