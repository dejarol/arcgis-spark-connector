package io.github.dejarol.arcgis.spark.connector.write

import io.github.dejarol.arcgis.spark.connector.core.models.{DefinesFieldsAndGeometry, EsriGeometryType}
import io.github.dejarol.arcgis.spark.connector.core.schema.SchemaUtils
import io.github.dejarol.arcgis.spark.connector.write.config.WriteConfig
import io.github.dejarol.arcgis.spark.connector.write.decoding.{InternalRowToArcgisFeatureDecoder, InternalRowToArcgisFeatureDecoderImpl}
import org.apache.spark.sql.catalyst.InternalRow
import org.apache.spark.sql.connector.write.{DataWriter, DataWriterFactory}
import org.apache.spark.sql.types.StructType

/**
 * TODO
 */
class ArcgisDataWriterFactory(
                               private val config: WriteConfig,
                               private val schema: StructType
                             )
  extends DataWriterFactory {

  /** TODO
   * @param partitionId
   * @param taskId
   * @return
   */
  override def createWriter(partitionId: Int, taskId: Long): DataWriter[InternalRow] = {

    val featureLayerDefinition = config.getFeatureLayerDefinition
    new ArcgisDataWriter(
      config,
      InternalRowToArcgisFeatureDecoderImpl.build(
        config,
        schema,
        SchemaUtils.GEOMETRY_COLUMN_NAME,
        featureLayerDefinition.getFields(), featureLayerDefinition.getGeometryType()
      )
    )
  }
}
