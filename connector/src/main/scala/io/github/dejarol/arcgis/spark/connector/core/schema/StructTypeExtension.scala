package io.github.dejarol.arcgis.spark.connector.core.schema

import org.apache.spark.sql.types.{DataType, DataTypes, StructType}

import scala.language.implicitConversions

/**
 * TODO
 * @param schema
 */
case class StructTypeExtension(private val schema: StructType) {

  private def existsFieldWithNameAndType(
                                          name: String,
                                          `type`: DataType
                                        ): Boolean = {

    schema.exists {
      field =>
        field.name.equals(name) &
          field.dataType.equals(`type`)
    }
  }

  def containsXCoordinate(): Boolean = {

    existsFieldWithNameAndType(
      "x", DataTypes.DoubleType
    )
  }

  def containsYCoordinate(): Boolean = {

    existsFieldWithNameAndType(
      "y", DataTypes.DoubleType
    )
  }

  def containsSpatialReference(): Boolean = {

    val srSchema = schema.collectFirst {
      case field if field.name.equals("spatialReference") =>
        field.dataType
    }

    srSchema match {
      case Some(s: StructType) =>
        StructTypeExtension(s)
          .existsFieldWithNameAndType(
            "wkid", DataTypes.IntegerType
          )
      case _ => false
    }
  }
}

object StructTypeExtension {

  /**
   * TODO
   * @param schema
   * @return
   */
  implicit def toExtension(schema: StructType): StructTypeExtension = StructTypeExtension(schema)
}
