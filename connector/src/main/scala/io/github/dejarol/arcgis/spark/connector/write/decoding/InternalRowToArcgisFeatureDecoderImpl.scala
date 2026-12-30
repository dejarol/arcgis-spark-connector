package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.models.{ArcgisFeature, EsriFieldType, EsriGeometryType, FeatureLayerField}
import io.github.dejarol.arcgis.spark.connector.core.schema.{SchemaUtils, SparkGeometryTypes}
import org.apache.spark.sql.catalyst.InternalRow
import org.apache.spark.sql.types.{DataType, DateType, DoubleType, FloatType, IntegerType, StringType, StructType, TimestampType}
import org.json4s.{JObject, JValue}

/** TODO
 * @param attributesDecoders
 * @param geometryDecoder
 */
case class InternalRowToArcgisFeatureDecoderImpl(
                                                  private val attributesDecoders: Map[InternalColumn, SparkInternalValueDecoder],
                                                  private val geometryDecoder: (InternalColumn, SparkInternalValueDecoder)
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
          InternalColumn(field.name, i, field.dataType),
          layerFieldsMap(field.name).`type`
        )
    }.toMap

    // [2] From the previous set of fields, detect those Spark fields whose
    // datatype is compatible with the related EsriFieldType
    val encodableAttributes = sparkFieldsWithNamesakeLayerField.collect {
      case (column, esriDType) if attributeDecoderFor(column.dtype, esriDType).isDefined =>
        (column, attributeDecoderFor(column.dtype, esriDType).get)
    }

    // [3] If no field can be encoded, throw an exception
    val geometryField = schema(geometryColName)
    val geometryFieldOrdinal = schema.indexOf(geometryField)
    val geometryDecoder = geometryDecoderFor(geometryField.dataType, geometryType)
    if (encodableAttributes.nonEmpty) {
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
   * @param geometryColumnSparkDtype
   * @param esriGeometryType
   * @return
   */
  private[decoding] def geometryDecoderFor(
                                            geometryColumnSparkDtype: DataType,
                                            esriGeometryType: EsriGeometryType
                                          ): Option[SparkInternalValueDecoder] = {

    (geometryColumnSparkDtype, esriGeometryType) match {
      case (s: StructType, EsriGeometryType.POINT) if s.equals(SparkGeometryTypes.POINT) => None
      case (s: StructType, EsriGeometryType.POLYGON) if s.equals(SparkGeometryTypes.POLYGON) => None
      case _ => None
    }
  }
}
