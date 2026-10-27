package io.github.dejarol.arcgis.spark.connector.write

import org.apache.spark.sql.catalyst.InternalRow
import org.apache.spark.sql.connector.write.{DataWriter, DataWriterFactory}

/**
 * TODO
 */
class ArcgisDataWriterFactory
  extends DataWriterFactory {

  /** TODO
   * @param partitionId
   * @param taskId
   * @return
   */
  override def createWriter(partitionId: Int, taskId: Long): DataWriter[InternalRow] = {

    new ArcgisDataWriter(null, null)
  }
}
