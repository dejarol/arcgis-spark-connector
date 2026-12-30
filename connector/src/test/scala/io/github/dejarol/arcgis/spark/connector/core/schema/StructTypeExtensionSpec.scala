package io.github.dejarol.arcgis.spark.connector.core.schema

import io.github.dejarol.arcgis.spark.connector.core.BasicSpec
import org.apache.spark.sql.types.{DataTypes, StructField, StructType}

class StructTypeExtensionSpec
  extends BasicSpec {

  import StructTypeExtension._

  private lazy val nameField = StructField("name", DataTypes.StringType)

  describe(anInstanceOf[StructTypeExtension]) {
    describe(SHOULD) {
      describe("indicate whether a schema contains") {
        it("an X coordinate") {

          val x = StructField("x", DataTypes.DoubleType)

          StructType(Seq.empty).containsXCoordinate() shouldBe false
          StructType(Seq(nameField)).containsXCoordinate() shouldBe false
          StructType(Seq(x)).containsXCoordinate() shouldBe true
          StructType(Seq(nameField, x)).containsXCoordinate() shouldBe true
        }

        it("an Y coordinate") {

          val y = StructField("y", DataTypes.DoubleType)

          StructType(Seq.empty).containsYCoordinate() shouldBe false
          StructType(Seq(nameField)).containsYCoordinate() shouldBe false
          StructType(Seq(y)).containsYCoordinate() shouldBe true
          StructType(Seq(nameField, y)).containsYCoordinate() shouldBe true
        }

        it("a spatial reference") {

          val sr = StructType(
            Seq(
              StructField("wkid", DataTypes.IntegerType)
            )
          )

          StructType(Seq.empty).containsSpatialReference() shouldBe false
          StructType(Seq(nameField)).containsSpatialReference() shouldBe false
          StructType(Seq(StructField("sr", sr))).containsSpatialReference() shouldBe false
          StructType(Seq(StructField("spatialReference", sr))).containsSpatialReference() shouldBe true
        }
      }
    }
  }
}
