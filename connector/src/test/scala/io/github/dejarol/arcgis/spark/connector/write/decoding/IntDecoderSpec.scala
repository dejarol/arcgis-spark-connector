package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.BasicSpec
import org.json4s.JsonAST.JInt

class IntDecoderSpec
  extends BasicSpec {

  describe(anInstanceOf[IntDecoder]) {
    describe(SHOULD) {
      describe("decode") {
        it("integers to JSON integers") {

          val value = new IntDecoder().decode(42)

          value shouldBe a [JInt]
          value.asInstanceOf[JInt].num shouldBe 42
        }
      }
    }
  }
}
