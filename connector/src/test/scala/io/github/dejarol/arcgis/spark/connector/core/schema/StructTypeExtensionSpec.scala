package io.github.dejarol.arcgis.spark.connector.core.schema

import io.github.dejarol.arcgis.spark.connector.core.{BasicSpec, SparkDataTypeFactoryMixins}
import org.apache.spark.sql.types.{DataTypes, StructField, StructType}
import org.scalatest.OptionValues

class StructTypeExtensionSpec
  extends BasicSpec
    with SparkDataTypeFactoryMixins
    with OptionValues {

  import StructTypeExtension._

  private lazy val stringField = StructField("name", DataTypes.StringType)
  private lazy val xField = coordinateField("x")
  private lazy val yField = coordinateField("y")
  private lazy val emptySchema = StructType(Seq.empty)

  describe(anInstanceOf[StructTypeExtension]) {
    describe(SHOULD) {
      describe("return") {
        describe("the index of a field") {
          it("both safely and unsafely") {

            // Case 1: the field exists
            val schema = structType(xField)
            schema.safeIndexOfField(xField.name).value shouldBe 0
            schema.unsafeIndexOfField(xField.name) shouldBe 0

            // Case 2: the field doesn't exist
            emptySchema.safeIndexOfField("x") shouldBe empty
            an[IllegalArgumentException] shouldBe thrownBy {
              emptySchema.unsafeIndexOfField("x")
            }
          }
        }

        it("the ordinal of field 'latestWkid'") {

          // Case 1: the field does not exist
          emptySchema.latestWKIDOrdinal() shouldBe empty

          // Case 2: the field exists, but the datatype is wrong
          structType("latestWkid", DataTypes.StringType).latestWKIDOrdinal() shouldBe empty

          // Case 3: the field truly exists
          structType("latestWkid", DataTypes.IntegerType).latestWKIDOrdinal().value shouldBe 0
        }
      }

      describe("indicate whether a schema contains") {
        it("a candidate coordinate field") {

          // Case 1: The field does not exist
          emptySchema.existsCoordinateFieldWithName(stringField.name) shouldBe false

          // Case 2: The field exists, but it's not a double
          structType(stringField).existsCoordinateFieldWithName(stringField.name) shouldBe false

          // Case 3: A valid coordinate field exists
          structType(xField).existsCoordinateFieldWithName(xField.name) shouldBe true
        }

        it("both X and Y coordinates") {

          structType(xField, yField).containsBothXAndYCoordinates() shouldBe true
          structType(xField).containsBothXAndYCoordinates() shouldBe false
          structType(yField).containsBothXAndYCoordinates() shouldBe false
          structType(stringField).containsBothXAndYCoordinates() shouldBe false
        }
      }

      describe("offer methods for managing the spatialReference") {
        describe("when") {
          it("a field named 'spatialReference' does not exist") {

            emptySchema.containsSpatialReference() shouldBe false
            an[IllegalStateException] shouldBe thrownBy {
              emptySchema.unsafeSpatialReferenceSchema()
            }
          }

          it("a field named 'spatialReference' exists, but its datatype is wrong") {

            val schema = structType("spatialReference", DataTypes.StringType)
            schema.containsSpatialReference() shouldBe false
            an[IllegalStateException] shouldBe thrownBy {
              schema.unsafeSpatialReferenceSchema()
            }
          }

          it("the field truly exists") {

            val schema = structType("spatialReference", SparkGeometryTypes.SPATIAL_REFERENCE_TYPE)
            schema.containsSpatialReference() shouldBe true
            noException shouldBe thrownBy {
              schema.unsafeSpatialReferenceSchema()
            }
          }
        }
      }
    }
  }
}
