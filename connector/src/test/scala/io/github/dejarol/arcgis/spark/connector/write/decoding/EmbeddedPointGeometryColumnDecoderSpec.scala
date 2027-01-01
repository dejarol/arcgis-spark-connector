package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.schema.SparkGeometryTypes
import io.github.dejarol.arcgis.spark.connector.core.{BasicSpec, IllegalGeometryColumnException, SparkDataTypeFactoryMixins}
import org.apache.spark.sql.types.{DataTypes, StructField}
import org.scalatest.OptionValues

class EmbeddedPointGeometryColumnDecoderSpec
  extends BasicSpec
    with SparkDataTypeFactoryMixins
    with OptionValues {

  private lazy val geometryColumnName = "shape"
  private lazy val xField = coordinateField("x")
  private lazy val yField = coordinateField("y")
  private lazy val spatialReferenceField = StructField(
    "spatialReference",
    SparkGeometryTypes.SPATIAL_REFERENCE_TYPE
  )

  describe(`object`[EmbeddedPointGeometryColumnDecoder]) {
    describe(SHOULD) {
      describe("raise an exception, while building the decoder, whenever") {
        it("the field does not exist in the schema") {

          val schema = structType("id", DataTypes.IntegerType)

          a[IllegalArgumentException] shouldBe thrownBy {
            EmbeddedPointGeometryColumnDecoder.builder(
              schema, geometryColumnName
            ).build()
          }
        }

        it("the field is not a StructType") {

          val schema = structType(geometryColumnName, DataTypes.StringType)

          a[IllegalGeometryColumnException] shouldBe thrownBy {
            EmbeddedPointGeometryColumnDecoder.builder(
              schema, geometryColumnName
            ).build()
          }
        }

        it("the field is a StructType that does not contain x, y, or spatialReference") {

          // Case 1: only y and sr
          val withoutX = structType(
            geometryColumnName, structType(yField, spatialReferenceField)
          )

          // Case 2: only x and sr
          val withoutY = structType(
            geometryColumnName, structType(xField, spatialReferenceField)
          )

          // Case 3: without sr
          val withoutSpatialReference = structType(
            geometryColumnName, structType(xField, yField)
          )

          a[IllegalGeometryColumnException] shouldBe thrownBy {
            EmbeddedPointGeometryColumnDecoder.builder(
              withoutX, geometryColumnName
            ).build()
          }

          a[IllegalGeometryColumnException] shouldBe thrownBy {
            EmbeddedPointGeometryColumnDecoder.builder(
              withoutY, geometryColumnName
            ).build()
          }

          a[IllegalGeometryColumnException] shouldBe thrownBy {
            EmbeddedPointGeometryColumnDecoder.builder(
              withoutSpatialReference, geometryColumnName
            ).build()
          }
        }
      }

      describe("build a decoder when") {
        it("x, y and full spatialReference are there") {

          val schema = structType(
            Map(
              "id" -> DataTypes.IntegerType,
              geometryColumnName -> SparkGeometryTypes.POINT
            )
          )

          val decoder = EmbeddedPointGeometryColumnDecoder.builder(
            schema, geometryColumnName
          ).build()

          decoder shouldBe an[EmbeddedPointGeometryColumnDecoder]
          val concreteDecoder = decoder.asInstanceOf[EmbeddedPointGeometryColumnDecoder]
          concreteDecoder.geometryColumnOrdinal shouldBe 1
          concreteDecoder.xOrdinal shouldBe 0
          concreteDecoder.yOrdinal shouldBe 1
          concreteDecoder.srOrdinal shouldBe 2
          concreteDecoder.wkidOrdinal shouldBe 0
          concreteDecoder.latestWKIDOrdinal.value shouldBe 1
        }

        it("x, y and partial spatialReference are there") {

          val geometryWithJustWkid = structType(
            Map(
              "x" -> DataTypes.DoubleType,
              "y" -> DataTypes.DoubleType,
              "spatialReference" -> structType("wkid", DataTypes.IntegerType)
            )
          )

          val schema = structType(
            Map(
              "id" -> DataTypes.IntegerType,
              geometryColumnName -> geometryWithJustWkid
            )
          )

          val decoder = EmbeddedPointGeometryColumnDecoder.builder(
            schema, geometryColumnName
          ).build()

          decoder shouldBe an[EmbeddedPointGeometryColumnDecoder]
          val concreteDecoder = decoder.asInstanceOf[EmbeddedPointGeometryColumnDecoder]
          concreteDecoder.geometryColumnOrdinal shouldBe 1
          concreteDecoder.xOrdinal shouldBe 0
          concreteDecoder.yOrdinal shouldBe 1
          concreteDecoder.srOrdinal shouldBe 2
          concreteDecoder.wkidOrdinal shouldBe 0
          concreteDecoder.latestWKIDOrdinal shouldBe empty
        }
      }
    }
  }
}
