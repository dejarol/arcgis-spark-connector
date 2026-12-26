package io.github.dejarol.arcgis.spark.connector

import io.github.dejarol.arcgis.spark.connector.core.models.ArcgisFeature
import org.json4s.JsonAST.JValue

/**
 * Mix-in helpers that build ArcGIS features for tests.
 *
 * @since 0.4.0
 */
trait ArcgisFeatureFactoryMixins
  extends JValueFactoryMixins {

  /**
   * Builds a point feature with the given attributes and coordinates.
   *
   * When `wkid` is unset, the geometry uses spatial reference `4326`.
   *
   * @param attributes feature attributes keyed by field name
   * @param x          point x coordinate
   * @param y          point y coordinate
   * @param wkid       optional well-known ID of the spatial reference
   * @return a point feature with the given attributes and geometry
   * @since 0.4.0
   */
  protected final def pointFeature(
                                    attributes: Map[String, JValue],
                                    x: Double,
                                    y: Double,
                                    wkid: Option[Int] = None
                                  ): ArcgisFeature = {
    ArcgisFeature(
      attributes,
      Some(
        jObject(
          Map(
            "x" -> jDouble(x),
            "y" -> jDouble(y),
            "spatialReference" -> jObject(
              Map("wkid" -> jInt(wkid.getOrElse(4326)))
            )
          )
        )
      )
    )
  }
}
