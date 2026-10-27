package io.github.dejarol.arcgis.spark.connector.write

import org.apache.spark.sql.connector.write.streaming.StreamingWrite
import org.apache.spark.sql.connector.write.{BatchWrite, Write}

/**
 * TODO
 */
class ArcgisWrite
  extends Write {

  /** TODO
   * @return
   */
  override def toBatch: BatchWrite = {

    new ArcgisBatchWrite()
  }

  /** TODO
   * @return
   */
  override def toStreaming: StreamingWrite = {

    // TODO: throw custom exception
    null
  }
}
