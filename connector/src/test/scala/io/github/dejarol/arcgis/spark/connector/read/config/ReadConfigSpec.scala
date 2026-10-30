package io.github.dejarol.arcgis.spark.connector.read.config

import io.github.dejarol.arcgis.spark.connector.core.ConfigSpec
import org.apache.spark.sql.util.CaseInsensitiveStringMap
import org.scalatest.OptionValues

import java.util

class ReadConfigSpec
  extends ConfigSpec
    with OptionValues {

  import ConfigSpec._

  private lazy val emptyReadConfig: ReadConfig = ReadConfig(EMPTY_CIMAP)

  describe(`object`[ReadConfig]) {
    describe(SHOULD) {
      describe("create an instance from") {
        it("a single CI map") {

          val ciMap: CaseInsensitiveStringMap = new CaseInsensitiveStringMap(
            new util.HashMap[String, String]() {{
              put("k1", "v1")
            }}
          )

          val config = ReadConfig.fromCIMap(ciMap)
          config should contain key "k1"
        }

        it("the union of CI maps") {

          val first: util.Map[String, String] = new util.HashMap[String, String]() {{
            put("k1", "v1")
            put("k2", "v2")
          }}

          val second: util.Map[String, String] = new util.HashMap[String, String]() {{
            put("k2", "v3")
          }}

          val config = ReadConfig.fromUnionOf(
            new CaseInsensitiveStringMap(first),
            new CaseInsensitiveStringMap(second)
          )

          config should contain key "k1"
          config should contain key "k2"
          config("k1") shouldBe "v1"
          config("k2") shouldBe "v3"
        }
      }
    }
  }

  describe(anInstanceOf[ReadConfig]) {
    describe(SHOULD) {
      describe("retrieve") {

        it("query options") {

          emptyReadConfig.queryLayerConfig shouldBe empty

          val queryConfig = ReadConfig(
            createCIMap(
              Map(
                ReadConfig.QUERY_PREFIX + "k1" -> "v1",
                "k2" -> "v2"
              )
            )
          ).queryLayerConfig

          queryConfig shouldNot be(empty)
          queryConfig should contain key "k1"
          queryConfig shouldNot contain key "k2"
        }

        it("partitioning options") {

          emptyReadConfig.partitioningConfig shouldBe empty

          val partitioningConfig = ReadConfig(
            createCIMap(
              Map(
                ReadConfig.PARTITIONING_PREFIX + "k1" -> "v1",
                "k2" -> "v2"
              )
            )
          ).partitioningConfig

          partitioningConfig shouldNot be(empty)
          partitioningConfig should contain key "k1"
          partitioningConfig shouldNot contain key "k2"
        }

        it("pushdownPredicate") {

          // [1] Empty config: should return default
          emptyReadConfig.pushdownPredicate shouldBe true

          // [2] Non-empty config: should retrieve the user-provided value
          ReadConfig(
            createSingletonCIMap(ReadConfig.PUSHDOWN_PREDICATE_KEY, "false")
          ).pushdownPredicate shouldBe false

          ReadConfig(
            createSingletonCIMap(ReadConfig.PUSHDOWN_PREDICATE_KEY, "true")
          ).pushdownPredicate shouldBe true
        }
      }

      describe("enrich the existing options with") {
        it("outFields") {

          val outFields = Seq("ID", "NAME")
          emptyReadConfig.queryLayerConfig.outFields shouldBe empty
          emptyReadConfig.withOutFields(
            outFields
          ).queryLayerConfig.outFields.value should contain theSameElementsAs outFields
        }

        it("returnGeometry") {

          val flag = true
          emptyReadConfig.queryLayerConfig.returnGeometry shouldBe empty
          emptyReadConfig.withReturnGeometry(
            flag
          ).queryLayerConfig.returnGeometry.value shouldBe flag
        }

        it("where") {

          // Empty config should have no where
          emptyReadConfig.queryLayerConfig.where shouldBe empty

          // Empty config enriched with an empty Seq should have no where
          emptyReadConfig.withWhere(Seq.empty).queryLayerConfig.where shouldBe empty

          // Empty config enriched with one condition should have that where
          val (first, second) = ("GEOID = '01'", "NAME = 'john'")
          emptyReadConfig.withWhere(Seq(first)).queryLayerConfig.where.value shouldBe first

          // Empty config enriched with 2 conditions should have the logical AND of the 2 conditions
          emptyReadConfig.withWhere(
            Seq(first, second)
          ).queryLayerConfig.where.value shouldBe s"($first) and ($second)"

          // Non-empty config enriched with 1 condition should have the logical AND of the 2 conditions
          ReadConfig(
            createSingletonCIMap(
              ReadConfig.QUERY_PREFIX + QueryLayerConfig.WHERE_KEY, first
            )
          ).withWhere(Seq(second)).queryLayerConfig.where.value shouldBe s"($first) and ($second)"

          // Non-empty config enriched with 2 conditions should have the logical AND of the 3 conditions
          ReadConfig(
            createSingletonCIMap(
              ReadConfig.QUERY_PREFIX + QueryLayerConfig.WHERE_KEY, first
            )
          ).withWhere(Seq(first, second)).queryLayerConfig.where.value shouldBe s"($first) and ($first) and ($second)"
        }
      }
    }
  }
}
