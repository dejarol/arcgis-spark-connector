package io.github.dejarol.arcgis.spark.connector.write

import io.github.dejarol.arcgis.spark.connector.write.config.WriteConfig
import org.apache.spark.sql.connector.write.streaming.StreamingWrite
import org.apache.spark.sql.connector.write.{BatchWrite, Write}
import org.apache.spark.sql.types.StructType

/**
 * TODO
 */
class ArcgisWrite(
                   private val config: WriteConfig,
                   private val schema: StructType
                 )
  extends Write {

  /** TODO
   * @return
   */
  override def toBatch: BatchWrite = {

    new ArcgisBatchWrite(config, schema)
  }

  /** TODO
   * @return
   */
  override def toStreaming: StreamingWrite = {

    // TODO: throw custom exception
    null
  }
}
