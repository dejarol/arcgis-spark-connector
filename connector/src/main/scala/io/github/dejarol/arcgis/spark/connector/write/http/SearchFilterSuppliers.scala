package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.models.SearchItemType
import io.github.dejarol.arcgis.spark.connector.core.utils.Strings

object SearchFilterSuppliers {

  /** TODO
   * @param title
   * @param `type`
   * @return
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
