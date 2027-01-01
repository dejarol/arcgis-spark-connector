package io.github.dejarol.arcgis.spark.connector.core

import org.apache.spark.sql.types.{DataType, DataTypes, StructField, StructType}

/**
 * Mix-in helpers that build Spark SQL struct fields and schemas for tests.
 *
 * @since 0.4.0
 */
trait SparkDataTypeFactoryMixins {

  /**
   * Builds a double-typed struct field used as a point coordinate.
   *
   * @param name field name
   * @return a struct field of type double
   * @since 0.4.0
   */
  protected final def coordinateField(name: String): StructField = {

    StructField(
      name, DataTypes.DoubleType
    )
  }

  /**
   * Builds a Spark schema from one or more struct fields.
   *
   * @param field first field of the schema
   * @param other remaining fields of the schema
   * @return a schema containing `field` followed by `other`
   * @since 0.4.0
   */
  protected final def structType(field: StructField, other: StructField*): StructType = {

    StructType(field +: other)
  }

  /**
   * Builds a Spark schema with a single named field.
   *
   * @param name  field name
   * @param `type` field data type
   * @return a schema containing only that field
   * @since 0.4.0
   */
  protected final def structType(name: String, `type`: DataType): StructType = {

    StructType(
      Seq(
        StructField(name, `type`)
      )
    )
  }

  /**
   * Builds a Spark schema from field names and data types.
   *
   * @param fields field names mapped to data types
   * @return a schema containing one field per map entry
   * @since 0.4.0
   */
  protected final def structType(fields: Map[String, DataType]): StructType = {

    StructType(
      fields.map {
        case (k, v) => StructField(k, v)
      }.toSeq
    )
  }
}
