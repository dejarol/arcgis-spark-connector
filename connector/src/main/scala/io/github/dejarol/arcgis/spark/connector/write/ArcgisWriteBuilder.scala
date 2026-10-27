package io.github.dejarol.arcgis.spark.connector.write

import org.apache.spark.sql.connector.write.{Write, WriteBuilder}

/**
 * TODO
 */
class ArcgisWriteBuilder
  extends WriteBuilder {

  /**
   * TODO
   * @return
   */
  override def build(): Write = {

    new ArcgisWrite()
  }
}
