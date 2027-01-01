package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.models.{ArcgisFeature, EsriFieldType, EsriGeometryType, FeatureLayerField}
import io.github.dejarol.arcgis.spark.connector.write.config.{GeometryConfig, WriteConfig}
import org.apache.spark.sql.catalyst.InternalRow
import org.apache.spark.sql.types._
import org.json4s.JValue

/** TODO
 * @param attributesDecoders
 * @param geometryDecoder
 */
case class InternalRowToArcgisFeatureDecoderImpl(
                                                  private val attributesDecoders: Map[OrdinalColumn, SparkInternalValueDecoder],
                                                  private val geometryDecoder: (OrdinalColumn, SparkInternalValueDecoder)
                                                )
  extends InternalRowToArcgisFeatureDecoder {

  override def decode(row: InternalRow): ArcgisFeature = {

    val attributes: Map[String, JValue] = attributesOf(row)
    val geometry: Option[JValue] = geometryOf(row)
    ArcgisFeature(attributes, geometry)
  }

  /** TODO
   * @param row
   * @return
   */
  private def attributesOf(row: InternalRow): Map[String, JValue] = {

    // Collect only not-null attributes
    attributesDecoders.collect {
      case (column, decoder) if !row.isNullAt(column.ordinal) =>
        (column.name, decoder.decode(row.get(column.ordinal, column.dtype)))
    }
  }

  /** TODO
   * @param row
   * @return
   */
  private def geometryOf(row: InternalRow): Option[JValue] = {

    val (column, decoder) = geometryDecoder
    if (!row.isNullAt(column.ordinal)) {
      Some(
        decoder.decode(
          row.get(column.ordinal, column.dtype)
        )
      )
    } else {
      None
    }
  }
}

object InternalRowToArcgisFeatureDecoderImpl {

  /**
   * TODO
   * @param schema
   * @param geometryColName
   * @param layerFields
   * @param geometryType
   * @return
   */
  def build(
             writeConfig: WriteConfig,
             schema: StructType,
             geometryColName: String,
             layerFields: Seq[FeatureLayerField],
             geometryType: EsriGeometryType,
           ): InternalRowToArcgisFeatureDecoder = {

    // [1] Detect which Spark fields match with layer fields
    val layerFieldsMap = layerFields.map(f => (f.name, f)).toMap
    val sparkFieldsWithNamesakeLayerField = schema.zipWithIndex.collect {
      case (field, i) if !field.name.equals(geometryColName) & layerFieldsMap.contains(field.name) =>
        (
          OrdinalColumn(field.name, i, field.dataType),
          layerFieldsMap(field.name).`type`
        )
    }.toMap

    // [2] From the previous set of fields, detect those Spark fields whose
    // datatype is compatible with the related EsriFieldType
    val decodableAttributes = sparkFieldsWithNamesakeLayerField.collect {
      case (column, esriDType) if attributeDecoderFor(column.dtype, esriDType).isDefined =>
        (column, attributeDecoderFor(column.dtype, esriDType).get)
    }

    // [3] If no field can be encoded, throw an exception
    val geometryField = schema(geometryColName)
    val geometryFieldOrdinal = schema.indexOf(geometryField)
    val geometryDecoder = geometryDecoderFor(geometryType, writeConfig, schema)
    if (decodableAttributes.nonEmpty) {
      null
    } else {
      throw new RuntimeException("TODO!")
    }
  }

  /**
   * TODO
   * @param sparkDType
   * @param esriDType
   * @return
   */
  private[decoding] def attributeDecoderFor(
                                             sparkDType: DataType,
                                             esriDType: EsriFieldType
                                           ): Option[SparkInternalValueDecoder] = {

    (sparkDType, esriDType) match {
      case (StringType, EsriFieldType.STRING) => Some(new UTF8StringDecoder())
      case (IntegerType, EsriFieldType.INTEGER) | (IntegerType, EsriFieldType.SMALL_INTEGER) => Some(new IntDecoder())
      case (DoubleType, EsriFieldType.DOUBLE) | (FloatType, EsriFieldType.DOUBLE) => Some(new DoubleDecoder())
      case (DateType, EsriFieldType.DATE) => Some(new DateDecoder())
      case (TimestampType, EsriFieldType.DATE) => Some(new TimestampDecoder())
      case _ => None
    }
  }

  /**
   * TODO
   */
  private[decoding] def geometryDecoderFor(
                                            esriGeometryType: EsriGeometryType,
                                            writeConfig: WriteConfig,
                                            schema: StructType
                                          ): GeometryDecoderBuilder = {

    esriGeometryType match {
      case EsriGeometryType.POLYGON => ???
      case EsriGeometryType.POINT => decoderForPoints(writeConfig.geometryConfig, schema)
    }
  }

  /**
   * TODO
   * @param geometryConfig
   * @param schema
   * @return
   */
  private[decoding] def decoderForPoints(
                                          geometryConfig: GeometryConfig,
                                          schema: StructType
                                        ): GeometryDecoderBuilder = {

    // If geometry column is specified,
    geometryConfig.geometryColumnName match {
      // return a builder whose decoder will retrieve everything from a single, embedded geometry column
      case Some(colName) => EmbeddedPointGeometryColumnDecoder.builder(schema, colName)

      // Otherwise, return a builder that creates the geometry on the fly, given 'x', 'y' and 'wkid'
      case None =>
        (geometryConfig.xColumnName(), geometryConfig.yColumnName(), geometryConfig.wkid) match {
          case (Some(xCol), Some(yCol), Some(wkid)) => XYPointGeometryDecoder.builder(schema, xCol, yCol, wkid)
          case _ =>

            // If any of 'x', 'y' or 'wkid' is unset, throw an exception
            val prefix = WriteConfig.GEOMETRY_PROPERTIES_PREFIX
            throw new IllegalStateException(
            f"When '${prefix + GeometryConfig.GEOMETRY_COLUMN_NAME_KEY}' is unset, " +
              f"you must specify all of the following options: " +
              f"'${prefix + GeometryConfig.X_KEY}' (longitude column), " +
              f"'${prefix + GeometryConfig.Y_KEY}' (latitude column) and " +
              f"'${prefix + GeometryConfig.WKID_KEY}' (the geometry wkid)"
          )
        }
    }
  }
}
