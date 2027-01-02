package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.BuilderOf
import io.github.dejarol.arcgis.spark.connector.core.models.{DefinesFieldsAndGeometry, EsriFieldType, EsriGeometryType}
import io.github.dejarol.arcgis.spark.connector.write.config.{GeometryConfig, WriteConfig}
import org.apache.spark.internal.Logging
import org.apache.spark.sql.types._

/**
 * TODO
 * @param writeConfig
 * @param schema
 * @param fieldsAndGeometry
 */
class InternalRowToArcgisFeatureDecoderBuilder(
                                                private val writeConfig: WriteConfig,
                                                private val schema: StructType,
                                                private val fieldsAndGeometry: DefinesFieldsAndGeometry
                                              )
  extends BuilderOf[InternalRowToArcgisFeatureDecoder]
    with Logging {

  private lazy val geometryConfig = writeConfig.geometryConfig

  override def build(): InternalRowToArcgisFeatureDecoder = {

    // [1] Detect which Spark fields match with layer fields
    val ordinalColumnsAndEsriTypes = matchEsriFieldsWithSparkFieldsByName()

    // [2] From the previous collection, detect those Spark fields
    // whose datatype is compatible with the related EsriFieldType
    val ordinalColumnsAndDecoders: Map[OrdinalColumn, SparkInternalValueDecoder] = setupAttributeDecoders(ordinalColumnsAndEsriTypes)

    // [3] If no field can be written (i.e. no field has a dedicated decoder),
    // better to throw an exception: writing these data won't make much sense
    InternalRowToArcgisFeatureDecoderImpl(
      ordinalColumnsAndDecoders,
      buildGeometryDecoder()
    )
  }

  private def matchEsriFieldsWithSparkFieldsByName(): Map[OrdinalColumn, EsriFieldType] = {

    val layerFields = fieldsAndGeometry.getFieldsAsMap()
    val isTheGeometryFieldPredicate: StructField => Boolean = writeConfig.geometryConfig.geometryColumnName match {
      case Some(value) => (f: StructField) => f.name.equals(value)
      case None => _ => false
    }

    // Create a map where the key is an Ordinal column (i.e. a reference to the original Spark column)
    // and the value is the corresponding EsriFieldType. This way we have, for each matched field,
    // both Spark data types and Esri data types
    val output: Map[OrdinalColumn, EsriFieldType] = schema.zipWithIndex.collect {
      case (field, i) if !isTheGeometryFieldPredicate(field) & layerFields.contains(field.name) =>
        (
          OrdinalColumn(field.name, i, field.dataType),
          layerFields(field.name).`type`
        )
    }.toMap

    // If no FeatureLayer field matches, throw an exception
    if (output.isEmpty) {
      throw new InternalRowDecoderBuilderException(
        InternalRowDecoderErrorCode.forNoFeatureLayerFieldMatchedByName()
      )
    }

    // Log FeatureLayer fields that cannot be mapped to DataFrame fields:
    // values for these fields will be null
    val nonMatchedFields: Set[String] = layerFields.keySet.diff(output.keySet.map(_.name))
    if (nonMatchedFields.nonEmpty) {
      log.warn(
        f"The following FeatureLayer fields (${nonMatchedFields.mkString(", ")}) cannot be matched by name to " +
          f"any DataFrame field. As a consequence, values for these layer fields will be null"
      )
    }

    output
  }

  private def setupAttributeDecoders(
                                      columnsAndEsriTypes: Map[OrdinalColumn, EsriFieldType]
                                    ): Map[OrdinalColumn, SparkInternalValueDecoder] = {

    // Iterate over the map:
    val ordinalColumnsAndDecoders: Map[OrdinalColumn, SparkInternalValueDecoder] = columnsAndEsriTypes
      .map {
        // try to find a decoder between the Spark data type and the Esri field type
        case (column, esriDType) => (column, attributeDecoderFor(column.dtype, esriDType))
      }.collect {
        // collect only those entries for which a decoder exists
        case (column, Some(value)) => (column, value)
      }

    // If no Feature layer field matches, better to throw an exception
    if (ordinalColumnsAndDecoders.isEmpty) {
      throw new InternalRowDecoderBuilderException(
        InternalRowDecoderErrorCode.forNoFeatureLayerFieldMatchedByNameAndType()
      )
    }

    // Log FeatureLayer fields that cannot be mapped to DataFrame fields as their datatypes are not compatible:
    // values for these fields will be null
    val incompatibleFields: Set[String] = columnsAndEsriTypes.keySet.diff(
      ordinalColumnsAndDecoders.keySet
    ).map(_.name)

    if (incompatibleFields.nonEmpty) {
      log.warn(
        f"The data type of these FeatureLayer fields (${incompatibleFields.mkString(", ")}) cannot be matched to" +
          f"the datatype of the namesake DataFrame field. As a consequence, values for these layer fields will be null"
      )
    }

    ordinalColumnsAndDecoders
  }

  /**
   * TODO
   * @param sparkDType
   * @param esriDType
   * @return
   */
  private def attributeDecoderFor(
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
  private def buildGeometryDecoder(): GeometryDecoder = {

    // Create a geometry decoder builder
    val builder: BuilderOf[GeometryDecoder] = fieldsAndGeometry.getGeometryType() match {
      case EsriGeometryType.POLYGON => ???
      case EsriGeometryType.POINT => decoderForPoints()
    }

    // Trigger the builder
    builder.build()
  }

  /**
   * TODO
   * @param geometryConfig
   * @param schema
   * @return
   */
  private[decoding] def decoderForPoints(): BuilderOf[GeometryDecoder] = {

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
              f"When writing to a point layer and '${prefix + GeometryConfig.GEOMETRY_COLUMN_NAME_KEY}' is unset, " +
                f"all of the following options must be specified " +
                f"'${prefix + GeometryConfig.X_KEY}' (longitude column), " +
                f"'${prefix + GeometryConfig.Y_KEY}' (latitude column) and " +
                f"'${prefix + GeometryConfig.WKID_KEY}' (the geometry wkid). " +
                f"Please make sure to set all of these properties correctly"
            )
        }
    }
  }
}
