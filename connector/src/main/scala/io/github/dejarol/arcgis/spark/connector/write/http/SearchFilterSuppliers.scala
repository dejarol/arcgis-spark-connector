package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.models.SearchItemType
import io.github.dejarol.arcgis.spark.connector.core.utils.Strings

object SearchFilterSuppliers {

  /**
   * Builds a search filter that matches an item by title and type.
   *
   * @param title  item title to match
   * @param `type` ArcGIS item type to match
   * @return a supplier that produces the ArcGIS search filter string
   * @since 0.4.0
   */
  def forItemWithTitle(
                        title: String,
                        `type`: SearchItemType
                      ): SearchFilterSupplier = {

    () => {
      s"title:${Strings.withDoubleQuote(title)} AND " +
        s"type:${Strings.withDoubleQuote(`type`.getAPIName)}"
    }
  }
}
