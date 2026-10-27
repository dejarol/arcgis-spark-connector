package io.github.dejarol.arcgis.spark.connector.write

import org.apache.spark.sql.connector.write.{BatchWrite, DataWriterFactory, PhysicalWriteInfo, WriterCommitMessage}

/**
 * TODO
 */
class ArcgisBatchWrite
  extends BatchWrite {

  /** TODO
   * @param info
   * @return
   */
  override def createBatchWriterFactory(info: PhysicalWriteInfo): DataWriterFactory = {

    new ArcgisDataWriterFactory()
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
