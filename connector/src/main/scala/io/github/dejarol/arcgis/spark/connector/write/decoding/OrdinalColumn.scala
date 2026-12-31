package io.github.dejarol.arcgis.spark.connector.write.decoding

import org.apache.spark.sql.types.DataType

/** TODO
 * @param name
 * @param ordinal
 * @param dtype
 */
case class OrdinalColumn(
                           name: String,
                           ordinal: Int,
                           dtype: DataType
                         )
