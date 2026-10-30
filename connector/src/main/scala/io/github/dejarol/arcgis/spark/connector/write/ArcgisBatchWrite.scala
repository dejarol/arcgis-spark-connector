package io.github.dejarol.arcgis.spark.connector.write

import io.github.dejarol.arcgis.spark.connector.write.config.WriteConfig
import org.apache.spark.sql.connector.write.{BatchWrite, DataWriterFactory, PhysicalWriteInfo, WriterCommitMessage}
import org.apache.spark.sql.types.StructType

/**
 * TODO
 */
class ArcgisBatchWrite(
                        private val config: WriteConfig,
                        private val schema: StructType
                      )
  extends BatchWrite {

  /** TODO
   * @param info
   * @return
   */
  override def createBatchWriterFactory(info: PhysicalWriteInfo): DataWriterFactory = {

    new ArcgisDataWriterFactory(config, schema)
  }

  /**
   * TODO
   * @param messages
   */
  override def commit(messages: Array[WriterCommitMessage]): Unit = {}

  /** TODO
   * @param messages
   */
  override def abort(messages: Array[WriterCommitMessage]): Unit = {}
}
