package io.github.dejarol.arcgis.spark.connector.core.models

import io.github.dejarol.arcgis.spark.connector.core.BasicSpec
import io.github.dejarol.arcgis.spark.connector.write.http.SearchItemType

class FeatureLayerDefinitionSpec
  extends BasicSpec {

  describe(anInstanceOf[FeatureLayerDefinition]) {
    describe(SHOULD) {
      it("filter fields by name, case-insensitively") {

        val definition = FeatureLayerDefinition(
          0, "points", EsriGeometryType.POINT, SearchItemType.FEATURE_LAYER, 1000,
          Seq(
            FeatureLayerField("ID", EsriFieldType.INTEGER),
            FeatureLayerField("Name", EsriFieldType.STRING)
          ),
          "ID"
        )

        definition.fields should have size 2
        definition.onlyWithFields(Seq.empty).fields should have size 2
        definition.onlyWithFields(Seq("name")).fields should have size 1
      }
    }
  }
}
