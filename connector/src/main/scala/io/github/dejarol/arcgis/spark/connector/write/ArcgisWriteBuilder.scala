package io.github.dejarol.arcgis.spark.connector.write

import io.github.dejarol.arcgis.spark.connector.write.config.WriteConfig
import org.apache.spark.sql.connector.write.{Write, WriteBuilder}
import org.apache.spark.sql.types.StructType

/**
 * TODO
 */
class ArcgisWriteBuilder(
                          private val config: WriteConfig,
                          private val schema: StructType
                        )
  extends WriteBuilder {

  /**
   * TODO
   * @return
   */
  override def build(): Write = {

    new ArcgisWrite(config, schema)
  }
}
