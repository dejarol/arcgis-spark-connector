package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.BasicSpec
import org.apache.spark.unsafe.types.UTF8String
import org.json4s.JsonAST.JString

class UTF8StringDecoderSpec
  extends BasicSpec {

  describe(anInstanceOf[UTF8StringDecoder]) {
    describe(SHOULD) {
      describe("decode") {
        it("UTF8 strings to JSON strings") {

          val value = new UTF8StringDecoder().decode(
            UTF8String.fromString("hello")
          )

          value shouldBe a [JString]
          value.asInstanceOf[JString].s shouldBe "hello"
        }
      }
    }
  }
}
