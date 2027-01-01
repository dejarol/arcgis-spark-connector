package io.github.dejarol.arcgis.spark.connector.write.decoding

import org.apache.spark.sql.types.DataType

/**
 * Identifies a Spark column by name, position, and data type.
 *
 * @param name    column name
 * @param ordinal column index in the row
 * @param dtype   Spark data type of the column
 * @since 0.4.0
 */
case class OrdinalColumn(
                           name: String,
                           ordinal: Int,
                           dtype: DataType
                         )
