package io.github.dejarol.arcgis.spark.connector.core.schema

import org.apache.spark.sql.types.{DataType, DataTypes, StructField, StructType}

import scala.language.implicitConversions

/**
 * Convenience lookups over a Spark [[StructType]] for geometry-related fields.
 *
 * @param schema Spark schema to inspect
 * @since 0.4.0
 */
case class StructTypeExtension(private val schema: StructType) {

  private val schemaMap: Map[String, StructField] = schema.fields.map {
    field => (field.name, field)
  }.toMap

  /**
   * Tests whether a named field exists and its data type matches a predicate.
   *
   * @param name      field name to look up
   * @param predicate condition applied to the field data type
   * @return `true` if the field exists and its type matches `predicate`
   * @since 0.4.0
   */
  private def existsFieldWithNameAndTypeThatMatchesPredicate(
                                                              name: String,
                                                              predicate: DataType => Boolean
                                                            ): Boolean = {

    schemaMap
      .get(name)
      .exists {
        f => predicate(f.dataType)
      }
  }

  /**
   * Returns the index of a named field when it exists.
   *
   * @param name field name to look up
   * @return the field index, or `None` if the field is absent
   * @since 0.4.0
   */
  def safeIndexOfField(name: String): Option[Int] = {

    schemaMap.get(name)
      .map(schema.indexOf)
  }

  /**
   * Returns the index of a named field.
   *
   * @param name field name to look up
   * @return the field index
   * @throws IllegalArgumentException if the field does not exist
   * @since 0.4.0
   */
  def unsafeIndexOfField(name: String): Int = {

    safeIndexOfField(name) match {
      case Some(value) => value
      case None => throw new IllegalArgumentException(
        f"Field $name does not exist. Available fields: [${schema.fieldNames.mkString(",")}]"
      )
    }
  }

  /**
   * Tests whether a named field exists and has type double.
   *
   * @param name field name to look up
   * @return `true` if the field exists and is a double
   * @since 0.4.0
   */
  def existsCoordinateFieldWithName(name: String): Boolean = {

    existsFieldWithNameAndTypeThatMatchesPredicate(
      name, _.equals(DataTypes.DoubleType)
    )
  }

  /**
   * Tests whether the schema contains both `x` and `y` double fields.
   *
   * @return `true` if both coordinate fields are present
   * @since 0.4.0
   */
  def containsBothXAndYCoordinates(): Boolean = {

    existsCoordinateFieldWithName("x") &
      existsCoordinateFieldWithName("y")
  }

  /**
   * Tests whether the schema contains an integer field named `wkid`.
   *
   * @return `true` if `wkid` exists and is an integer
   * @since 0.4.0
   */
  private def containsWKID(): Boolean = {

    existsFieldWithNameAndTypeThatMatchesPredicate(
      "wkid", _.equals(DataTypes.IntegerType)
    )
  }

  /**
   * Returns the index of an integer field named `latestWkid`.
   *
   * @return the field index, or `None` if the field is absent or not an integer
   * @since 0.4.0
   */
  def latestWKIDOrdinal(): Option[Int] = {

    schemaMap.get("latestWkid").collect {
      case s if s.dataType.equals(DataTypes.IntegerType) =>
        schema.indexOf(s)
    }
  }

  /**
   * Returns the nested schema of a valid `spatialReference` field.
   *
   * @return the spatial-reference schema, or `None` if the field is missing or invalid
   * @since 0.4.0
   */
  private def safeSpatialReferenceSchema(): Option[StructType] = {

    schemaMap
      .get("spatialReference")
      .map(_.dataType).collect {
      case struct: StructType if StructTypeExtension(struct).containsWKID() =>
        struct
    }
  }

  /**
   * Returns the nested schema of the `spatialReference` field.
   *
   * @return the spatial-reference schema
   * @throws java.lang.IllegalStateException if `spatialReference` is missing or is not a struct with an integer `wkid`
   * @since 0.4.0
   */
  def unsafeSpatialReferenceSchema(): StructType = {

    safeSpatialReferenceSchema() match {
      case Some(value) => value
      case None => throw new IllegalStateException(
        "This schema does not contain a valid 'spatialReference' field. " +
          "The field does not exist or does not have the expected data type " +
          "(a StructType containing an integer field named 'wkid')"
      )
    }
  }

  /**
   * Tests whether the schema contains a valid `spatialReference` field.
   *
   * @return `true` if `spatialReference` is a struct with an integer `wkid`
   * @since 0.4.0
   */
  def containsSpatialReference(): Boolean = safeSpatialReferenceSchema().isDefined
}

object StructTypeExtension {

  /**
   * Wraps a Spark schema with geometry-related lookup helpers.
   *
   * @param schema Spark schema to wrap
   * @return an extension over `schema`
   * @since 0.4.0
   */
  implicit def toExtension(schema: StructType): StructTypeExtension = StructTypeExtension(schema)
}
