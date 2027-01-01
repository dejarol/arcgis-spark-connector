package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.{BasicSpec, IllegalGeometryColumnException, SparkDataTypeFactoryMixins}
import org.apache.spark.sql.types.{DataTypes, StructField}

class XYPointGeometryDecoderSpec
  extends BasicSpec
    with SparkDataTypeFactoryMixins {

  private lazy val xField = coordinateField("x")
  private lazy val yField = coordinateField("y")

  describe(`object`[XYPointGeometryDecoder]) {
    describe(SHOULD) {
      describe("raise an exception, while building the decoder, whenever") {
        it("x column does not exist or it's not a double") {

          // Case 1: x field does not exist
          val case1Ex = the [IllegalGeometryColumnException] thrownBy {
            XYPointGeometryDecoder.builder(
              structType(StructField("hello", DataTypes.StringType), yField),
              "x", "y", 4326
            ).build()
          }

          case1Ex.getMessage should startWith ("Field 'x'")

          // Case 2: x field exists, but it's not a double
          val case2Ex = the [IllegalGeometryColumnException] thrownBy {
            XYPointGeometryDecoder.builder(
              structType(StructField("x", DataTypes.StringType), yField),
              "x", "y", 4326
            ).build()
          }

          case2Ex.getMessage should startWith ("Field 'x'")
        }

        it("y column does not exist or it's not a double") {

          // Case 1: y field does not exist
          val case1Ex = the [IllegalGeometryColumnException] thrownBy {
            XYPointGeometryDecoder.builder(
              structType(xField, StructField("hello", DataTypes.DateType)),
              "x", "y", 4326
            ).build()
          }

          case1Ex.getMessage should startWith ("Field 'y'")

          // Case 2: y field exists, but it's not a double
          val case2Ex = the [IllegalGeometryColumnException] thrownBy {
            XYPointGeometryDecoder.builder(
              structType(xField, StructField("y", DataTypes.StringType)),
              "x", "y", 4326
            ).build()
          }

          case2Ex.getMessage should startWith ("Field 'y'")
        }
      }

      describe("build the geometry decoder when") {
        it("both x and y exist and have the proper type") {

          val decoder = XYPointGeometryDecoder.builder(
            structType(StructField("name", DataTypes.StringType), xField, yField), "x", "y", 4326
          ).build()

          decoder shouldBe an[XYPointGeometryDecoder]
        }
      }
    }
  }
}
