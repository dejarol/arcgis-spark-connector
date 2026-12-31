package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.schema.SparkGeometryTypes
import io.github.dejarol.arcgis.spark.connector.core.{BasicSpec, IllegalGeometryColumnException}
import org.apache.spark.sql.types.{DataTypes, StructField, StructType}

class EmbeddedPointGeometryColumnDecoderBuilderSpec
  extends BasicSpec {

  private lazy val geometryColumnName = "shape"
  private lazy val xField = StructField("x", DataTypes.DoubleType)
  private lazy val yField = StructField("y", DataTypes.DoubleType)
  private lazy val spatialReferenceField = StructField(
    "spatialReference",
    SparkGeometryTypes.SPATIAL_REFERENCE_TYPE
  )

  describe(anInstanceOf[EmbeddedPointGeometryColumnDecoderBuilder]) {
    describe(SHOULD) {
      describe("raise an exception") {
        it("when the field does not exist in the schema") {

          val schema = StructType(
            Seq(
              StructField("id", DataTypes.IntegerType)
            )
          )

          a[IllegalArgumentException] shouldBe thrownBy {
            EmbeddedPointGeometryColumnDecoderBuilder(
              schema, geometryColumnName
            ).build()
          }
        }

        it("when the field is not a StructType") {

          val schema = StructType(
            Seq(
              StructField(geometryColumnName, DataTypes.StringType)
            )
          )

          a[IllegalGeometryColumnException] shouldBe thrownBy {
            EmbeddedPointGeometryColumnDecoderBuilder(
              schema, geometryColumnName
            ).build()
          }
        }

        it("when the field is a StructType that does not contain x, y, or spatialReference") {

          val withoutX = StructType(
            Seq(
              StructField(
                geometryColumnName,
                StructType(Seq(yField, spatialReferenceField))
              )
            )
          )
          val withoutY = StructType(
            Seq(
              StructField(
                geometryColumnName,
                StructType(Seq(xField, spatialReferenceField))
              )
            )
          )
          val withoutSpatialReference = StructType(
            Seq(
              StructField(
                geometryColumnName,
                StructType(Seq(xField, yField))
              )
            )
          )

          a[IllegalGeometryColumnException] shouldBe thrownBy {
            EmbeddedPointGeometryColumnDecoderBuilder(
              withoutX, geometryColumnName
            ).build()
          }
          a[IllegalGeometryColumnException] shouldBe thrownBy {
            EmbeddedPointGeometryColumnDecoderBuilder(
              withoutY, geometryColumnName
            ).build()
          }
          a[IllegalGeometryColumnException] shouldBe thrownBy {
            EmbeddedPointGeometryColumnDecoderBuilder(
              withoutSpatialReference, geometryColumnName
            ).build()
          }
        }
      }

      it("build a decoder when the geometry column is valid") {

        val schema = StructType(
          Seq(
            StructField("id", DataTypes.IntegerType),
            StructField(geometryColumnName, SparkGeometryTypes.POINT)
          )
        )

        noException shouldBe thrownBy {
          EmbeddedPointGeometryColumnDecoderBuilder(
            schema, geometryColumnName
          ).build()
        }
      }
    }
  }
}
