package io.github.dejarol.arcgis.spark.connector.write.config

import io.github.dejarol.arcgis.spark.connector.core.JavaScalaConverters
import io.github.dejarol.arcgis.spark.connector.core.config.{BaseConfig, PropertyConversions}
import io.github.dejarol.arcgis.spark.connector.core.models.{EsriGeometryType, FeatureLayerField}
import org.apache.spark.sql.catalyst.util.CaseInsensitiveMap
import org.apache.spark.sql.util.CaseInsensitiveStringMap

/** TODO
 * @param properties configuration entries keyed by property name
 */
case class WriteConfig(override protected val properties: CaseInsensitiveMap[String])
  extends BaseConfig(properties) {

  import WriteConfig._

  /**
   * TODO
   * @return
   */
  def batchSize: Int = {

    getAs[Int](
      BATCH_SIZE_KEY,
      PropertyConversions.ToInteger,
      BATCH_SIZE_DEFAULT
    )
  }

  def getFeatureLayerFieldsAndGeometry: (Seq[FeatureLayerField], EsriGeometryType) = {

    // TODO
    (Seq.empty, EsriGeometryType.POINT)
  }
}

object WriteConfig {

  /**
   * TODO
   */
  final val BATCH_SIZE_KEY = "batchSize"

  /**
   * TODO
   */
  final val BATCH_SIZE_DEFAULT = 250

  def fromCIMap(map: CaseInsensitiveStringMap): WriteConfig = {

    WriteConfig(
      CaseInsensitiveMap(
        JavaScalaConverters.javaMapToScalaMap(map)
      )
    )
  }
}
