package io.github.dejarol.arcgis.spark.connector.write.http

/** TODO
 * @param code
 * @param description
 */
case class AddResultError(
                           code: Int,
                           description: String
                         )

/** TODO
 * @param success
 * @param objectId
 * @param error
 */
case class AddResult(
                      success: Boolean,
                      objectId: Option[Int],
                      error: Option[AddResultError]
                    )

/** TODO
 * @param addResults
 */
case class AddFeaturesResponse(addResults: Seq[AddResult])
