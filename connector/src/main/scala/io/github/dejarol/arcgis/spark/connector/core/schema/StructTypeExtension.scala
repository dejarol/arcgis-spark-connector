package io.github.dejarol.arcgis.spark.connector.core.schema

import org.apache.spark.sql.catalyst.util.CaseInsensitiveMap
import org.apache.spark.sql.types.{DataType, DataTypes, StructField, StructType}

import scala.language.implicitConversions

/**
 * TODO
 * @param schema
 */
case class StructTypeExtension(private val schema: StructType) {

  private val schemaCaseInsensitiveMap: Map[String, StructField] = CaseInsensitiveMap(
    schema.fields.map {
      field => (field.name, field)
    }.toMap
  )

  private val schemaIndexMap: Map[String, Int] = CaseInsensitiveMap(
    schema.fieldNames.zipWithIndex.toMap
  )

  def dataTypeOf(name: String): Option[DataType] = schemaCaseInsensitiveMap.get(name).map(_.dataType)

  def existsFieldWithNameAndType(
                                  name: String,
                                  `type`: DataType
                                ): Boolean = {

    dataTypeOf(name).exists {
      _.equals(`type`)
    }
  }

  def safeIndexOfField(name: String): Option[Int] = schemaIndexMap.get(name)

  def unsafeIndexOfField(name: String): Int = {

    safeIndexOfField(name) match {
      case Some(value) => value
      case None =>
        throw new IllegalArgumentException(
          s"$name does not exist. Available: ${schema.fieldNames.mkString(", ")}"
        )
    }
  }

  def containsXCoordinate(): Boolean = existsFieldWithNameAndType("x", DataTypes.DoubleType)

  def containsYCoordinate(): Boolean = existsFieldWithNameAndType("y", DataTypes.DoubleType)

  def containsBothXAndYCoordinates(): Boolean = {

    containsXCoordinate() & containsYCoordinate()
  }

  def containsWKID(): Boolean = existsFieldWithNameAndType("wkid", DataTypes.IntegerType)

  def containsLatestWKID(): Boolean = existsFieldWithNameAndType("latestWkid", DataTypes.IntegerType)

  def safeSpatialReferenceSchema(): Option[StructType] = {

    import StructTypeExtension._

    dataTypeOf("spatialReference").collect {
      case s: StructType if s.containsWKID() => s
    }
  }
  def unsafeSpatialReferenceSchema(): StructType = {

    safeSpatialReferenceSchema().get
  }

  def containsSpatialReference(): Boolean = safeSpatialReferenceSchema().isDefined
}

object StructTypeExtension {

  /**
   * TODO
   * @param schema
   * @return
   */
  implicit def toExtension(schema: StructType): StructTypeExtension = StructTypeExtension(schema)
}
