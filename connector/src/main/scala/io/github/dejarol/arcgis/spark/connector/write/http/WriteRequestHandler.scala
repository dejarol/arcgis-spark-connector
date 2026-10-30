package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.http.BaseRequestHandler
import io.github.dejarol.arcgis.spark.connector.core.models.ArcgisFeature
import sttp.client4.SyncBackend
import sttp.model.Uri

case class WriteRequestHandler(override protected val backend: SyncBackend)
  extends BaseRequestHandler(backend) {

  def appendFeatures(
                      layerUri: Uri,
                      features: Seq[ArcgisFeature],
                      token: Option[String]
                    ): Unit = {


  }
}
