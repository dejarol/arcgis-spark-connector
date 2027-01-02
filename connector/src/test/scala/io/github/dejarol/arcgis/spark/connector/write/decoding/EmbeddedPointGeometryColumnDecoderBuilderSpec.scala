package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.schema.SparkGeometryTypes
import io.github.dejarol.arcgis.spark.connector.core.{BasicSpec, SparkDataTypeFactoryMixins}
import org.apache.spark.sql.types.{DataTypes, StructField}
import org.scalatest.OptionValues

class EmbeddedPointGeometryColumnDecoderBuilderSpec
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

  describe(anInstanceOf[EmbeddedPointGeometryColumnDecoderBuilder]) {
    describe(SHOULD) {
      describe("raise an exception, while building the decoder, whenever") {
        it("the field does not exist in the schema") {

          val schema = structType("id", DataTypes.IntegerType)
          val thrown = the[InternalRowDecoderBuilderException] thrownBy {
            EmbeddedPointGeometryColumnDecoderBuilder(
              schema, geometryColumnName
            ).build()
          }

          thrown.code() shouldBe InternalRowDecoderErrorCode.forNonExistingGeometryColumn(geometryColumnName)
        }

        it("the field is not a StructType") {

          val schema = structType(geometryColumnName, DataTypes.StringType)
          val thrown = the[InternalRowDecoderBuilderException] thrownBy {
            EmbeddedPointGeometryColumnDecoderBuilder(
              schema, geometryColumnName
            ).build()
          }

          thrown.code() shouldBe InternalRowDecoderErrorCode.forInvalidPointGeometryColumn(geometryColumnName)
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

          // Create the expected error code
          val expectedErrorCode = InternalRowDecoderErrorCode.forInvalidPointGeometryColumn(geometryColumnName)

          val throwsForCase1 = the[InternalRowDecoderBuilderException] thrownBy {
            EmbeddedPointGeometryColumnDecoderBuilder(
              withoutX, geometryColumnName
            ).build()
          }

          throwsForCase1.code() shouldBe expectedErrorCode

          val thrownForCase2 = the[InternalRowDecoderBuilderException] thrownBy {
            EmbeddedPointGeometryColumnDecoderBuilder(
              withoutY, geometryColumnName
            ).build()
          }

          thrownForCase2.code() shouldBe expectedErrorCode

          val thrownForCase3 = the[InternalRowDecoderBuilderException] thrownBy {
            EmbeddedPointGeometryColumnDecoderBuilder(
              withoutSpatialReference, geometryColumnName
            ).build()
          }

          thrownForCase3.code() shouldBe expectedErrorCode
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

          val decoder = EmbeddedPointGeometryColumnDecoderBuilder(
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

          val decoder = EmbeddedPointGeometryColumnDecoderBuilder(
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
