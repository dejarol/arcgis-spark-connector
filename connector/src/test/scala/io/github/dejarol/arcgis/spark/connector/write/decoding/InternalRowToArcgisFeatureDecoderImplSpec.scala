package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.BasicSpec
import io.github.dejarol.arcgis.spark.connector.core.models.EsriFieldType
import org.apache.spark.sql.types.{DataType, DateType, DoubleType, FloatType, IntegerType, StringType, TimestampType}
import org.scalatest.OptionValues

import scala.reflect.ClassTag

class InternalRowToArcgisFeatureDecoderImplSpec
  extends BasicSpec
    with OptionValues {

  import InternalRowToArcgisFeatureDecoderImpl._

  /** TODO
   * @param sparkType
   * @param esriType
   * @tparam T
   */
  private def assertAttributeDecoderOfType[T: ClassTag](
                                                         sparkType: DataType,
                                                         esriType: EsriFieldType
                                                       ): Unit = {

    attributeDecoderFor(sparkType, esriType).value shouldBe a[T]
  }

  describe(`object`[InternalRowToArcgisFeatureDecoderImpl]) {
    describe(SHOULD) {
      describe("evaluate the mapping for attributes") {
        it("as possible for these cases") {

          // String
          assertAttributeDecoderOfType[UTF8StringDecoder](StringType, EsriFieldType.STRING)

          // Numeric types
          assertAttributeDecoderOfType[IntDecoder](IntegerType, EsriFieldType.INTEGER)
          assertAttributeDecoderOfType[IntDecoder](IntegerType, EsriFieldType.SMALL_INTEGER)
          assertAttributeDecoderOfType[DoubleDecoder](DoubleType, EsriFieldType.DOUBLE)
          assertAttributeDecoderOfType[DoubleDecoder](FloatType, EsriFieldType.DOUBLE)

          // Date/Timestamp
          assertAttributeDecoderOfType[DateDecoder](DateType, EsriFieldType.DATE)
          assertAttributeDecoderOfType[TimestampDecoder](TimestampType, EsriFieldType.DATE)
        }
      }
    }
  }
}
