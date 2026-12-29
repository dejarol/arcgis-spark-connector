package io.github.dejarol.arcgis.spark.connector.write

import io.github.dejarol.arcgis.spark.connector.core.models.ArcgisFeature
import io.github.dejarol.arcgis.spark.connector.write.config.WriteConfig
import io.github.dejarol.arcgis.spark.connector.write.decoding.InternalRowToArcgisFeatureDecoder
import org.apache.spark.sql.catalyst.InternalRow
import org.apache.spark.sql.connector.write.{DataWriter, WriterCommitMessage}

/**
 * TODO
 */
class ArcgisDataWriter(
                        private val config: WriteConfig,
                        private val decoder: InternalRowToArcgisFeatureDecoder
                      )
  extends DataWriter[InternalRow] {

  private var featuresBuffer: Seq[ArcgisFeature] = Seq.empty

  /** TODO
   * @param record
   */
  override def write(record: InternalRow): Unit = {

    // Append current feature to the batch
    featuresBuffer = featuresBuffer :+ decoder.decode(record)
    if (featuresBuffer.size >= config.batchSize) {
      writeFeatures()
    }
  }

  /** TODO
   * @return
   */
  override def commit(): WriterCommitMessage = {

    writeFeatures()
    null
  }

  /**
   * TODO
   */
  override def abort(): Unit = ???

  /**
   * TODO
   */
  override def close(): Unit = writeFeatures()

  private def writeFeatures(): Unit = {

    if (featuresBuffer.nonEmpty) {
      config.appendFeatures(featuresBuffer)
      featuresBuffer = Seq.empty
    }
  }
}
