package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.http.BaseRequestHandler
import sttp.client4.SyncBackend

case class WriteRequestHandler(override protected val backend: SyncBackend)
  extends BaseRequestHandler(backend) {
}
