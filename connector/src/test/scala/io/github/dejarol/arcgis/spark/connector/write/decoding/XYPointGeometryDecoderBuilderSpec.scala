package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.{BasicSpec, SparkDataTypeFactoryMixins}
import org.apache.spark.sql.types.{DataTypes, StructField}

class XYPointGeometryDecoderBuilderSpec
  extends BasicSpec
    with SparkDataTypeFactoryMixins {

  private lazy val xField = coordinateField("x")
  private lazy val yField = coordinateField("y")

  describe(anInstanceOf[XYPointGeometryDecoderBuilder]) {
    describe(SHOULD) {
      describe("raise an exception, while building the decoder, whenever") {
        it("x column does not exist or it's not a double") {

          // Case 1: x field does not exist
          val case1Ex = the [InternalRowDecoderBuilderException] thrownBy {
            XYPointGeometryDecoderBuilder(
              structType(StructField("hello", DataTypes.StringType), yField),
              "x", "y", 4326
            ).build()
          }

          val expectedCode = InternalRowDecoderBuilderException.INVALID_XY_COLUMN
          case1Ex.errorCode shouldBe expectedCode

          // Case 2: x field exists, but it's not a double
          val case2Ex = the [InternalRowDecoderBuilderException] thrownBy {
            XYPointGeometryDecoderBuilder(
              structType(StructField("x", DataTypes.StringType), yField),
              "x", "y", 4326
            ).build()
          }

          case2Ex.errorCode shouldBe expectedCode
        }

        it("y column does not exist or it's not a double") {

          // Case 1: y field does not exist
          val case1Ex = the [InternalRowDecoderBuilderException] thrownBy {
            XYPointGeometryDecoderBuilder(
              structType(xField, StructField("hello", DataTypes.DateType)),
              "x", "y", 4326
            ).build()
          }

          val expectedCode = InternalRowDecoderBuilderException.INVALID_XY_COLUMN
          case1Ex.errorCode shouldBe expectedCode

          // Case 2: y field exists, but it's not a double
          val case2Ex = the [InternalRowDecoderBuilderException] thrownBy {
            XYPointGeometryDecoderBuilder(
              structType(xField, StructField("y", DataTypes.StringType)),
              "x", "y", 4326
            ).build()
          }

          case2Ex.errorCode shouldBe expectedCode
        }
      }

      describe("build the geometry decoder when") {
        it("both x and y exist and have the proper type") {

          val decoder = XYPointGeometryDecoderBuilder(
            structType(StructField("name", DataTypes.StringType), xField, yField), "x", "y", 4326
          ).build()

          decoder shouldBe an[XYPointGeometryDecoder]
        }
      }
    }
  }
}
