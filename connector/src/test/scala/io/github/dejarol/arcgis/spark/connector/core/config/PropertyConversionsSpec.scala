package io.github.dejarol.arcgis.spark.connector.core.config

import io.github.dejarol.arcgis.spark.connector.core.BasicSpec
import io.github.dejarol.arcgis.spark.connector.write.http.FeatureServiceQueryFormat
import sttp.model.Uri

class PropertyConversionsSpec
  extends BasicSpec {

  import PropertyConversions._

  describe(`object`[PropertyConversions.type ]) {
    describe(SHOULD) {
      describe("provide config conversions for") {
        it("integers") {

          ToInteger.apply("1") shouldBe 1
        }

        it("URIs") {

          val rawValue = "https://localhost:8080"
          ToUri.apply(rawValue) shouldBe Uri.unsafeParse(rawValue)
        }

        it("booleans") {

          ToBoolean.apply("false") shouldBe false
          ToBoolean.apply("true") shouldBe true
        }

        describe("to lists of") {
          it("strings") {

            toListOfString.apply("hello,world") should contain theSameElementsAs Seq("hello", "world")
            toListOfString.apply("hello, world") should contain theSameElementsAs Seq("hello", "world")
          }

          it("integers") {

            toListOfInt.apply("1,2") should contain theSameElementsAs Seq(1, 2)
            toListOfInt.apply("1, 2") should contain theSameElementsAs Seq(1, 2)
          }

          it("supported query formats") {

            val conversion = toListOfEnumValues[FeatureServiceQueryFormat]()
            conversion.apply("json") should contain theSameElementsAs Seq(FeatureServiceQueryFormat.JSON)
            conversion.apply("json, pbf") should contain theSameElementsAs Seq(
              FeatureServiceQueryFormat.JSON, FeatureServiceQueryFormat.PBF
            )
          }
        }
      }
    }
  }
}
