package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.models.{DefinesFieldsAndGeometry, EsriFieldType, EsriGeometryType, FeatureLayerField}
import io.github.dejarol.arcgis.spark.connector.core.{ConfigSpec, SparkDataTypeFactoryMixins}
import io.github.dejarol.arcgis.spark.connector.write.config.{GeometryConfig, WriteConfig}
import org.apache.spark.sql.types.{DataTypes, StructField, StructType}
import org.scalamock.scalatest.MockFactory

class InternalRowToArcgisFeatureDecoderBuilderSpec
  extends ConfigSpec
    with MockFactory
    with SparkDataTypeFactoryMixins {

  private lazy val (xField, yField) = (coordinateField("x"), coordinateField("y"))
  private lazy val emptyConfig = WriteConfig(EMPTY_CIMAP)

  /**
   * TODO
   * @param geometryType
   * @param fields
   * @return
   */
  private def mockFieldsAndGeometry(
                                   geometryType: EsriGeometryType,
                                   fields: Map[String, EsriFieldType]
                                   ): DefinesFieldsAndGeometry = {

    // Create a mock object that return the given geometry type and fields
    val fieldsAndGeometry = stub[DefinesFieldsAndGeometry]
    (fieldsAndGeometry.getGeometryType _).when().returns(geometryType)
    (fieldsAndGeometry.getFieldsAsMap _).when().returns(
      fields.map {
        case (k, v) => (k, FeatureLayerField(k, v))
      }
    )
    fieldsAndGeometry
  }

  private def buildFullDecoder(
                              writeConfig: WriteConfig,
                              structType: StructType,
                              mock: DefinesFieldsAndGeometry
                              ): InternalRowToArcgisFeatureDecoder = {

    new InternalRowToArcgisFeatureDecoderBuilder(
      writeConfig, structType, mock
    ).build()
  }

  describe(anInstanceOf[InternalRowToArcgisFeatureDecoderBuilder]) {
    describe(SHOULD) {
      describe("build the full row decoder when") {
        describe("for point geometries") {
          it("the geometry columns satisfy all requirements") {

          }

          it("coordinates columns are properly set") {

          }
        }
      }

      describe("throw an exception when") {
        it("no FeatureLayer field matches any DataFrame field by name") {

          val thrown = the[InternalRowDecoderBuilderException] thrownBy {
            buildFullDecoder(
              emptyConfig, structType("name", DataTypes.StringType),
              mockFieldsAndGeometry(
                EsriGeometryType.POINT,
                Map("id" -> EsriFieldType.STRING)
              )
            )
          }

          thrown.errorCode shouldBe InternalRowDecoderBuilderException.NO_FEATURE_LAYER_FIELD_MATCHED_BY_NAME
        }

        it("at least one FeatureLayer field matches by name, but its datatype is incompatible") {

          val thrown = the[InternalRowDecoderBuilderException] thrownBy {
            buildFullDecoder(
              emptyConfig, structType("name", DataTypes.StringType),
              mockFieldsAndGeometry(
                EsriGeometryType.POINT,
                Map("name" -> EsriFieldType.DATE)
              )
            )
          }

          thrown.errorCode shouldBe InternalRowDecoderBuilderException.NO_FEATURE_LAYER_FIELD_MATCHED_BY_NAME_AND_TYPE
        }

        describe("at least one FeatureLayer field fully matches, but") {
          describe("for point geometries") {
            it("geometry column does not exist") {

              // A candidate geometry column ('point') exists in the schema,
              // but the user configured 'shape' (i.e. a non-existing column)
              val thrown = the[InternalRowDecoderBuilderException] thrownBy {
                buildFullDecoder(
                  WriteConfig(
                    createSingletonCIMap(WriteConfig.GEOMETRY_PROPERTIES_PREFIX + GeometryConfig.GEOMETRY_COLUMN_NAME_KEY, "shape")
                  ),
                  structType(
                    Map(
                      "id" -> DataTypes.StringType,
                      "point" -> structType(
                        xField, yField, StructField("spatialReference", structType("wkid", DataTypes.IntegerType))
                      )
                    )
                  ),
                  mockFieldsAndGeometry(
                    EsriGeometryType.POINT,
                    Map("id" -> EsriFieldType.STRING)
                  )
                )
              }

              thrown.errorCode shouldBe InternalRowDecoderBuilderException.GEOMETRY_COLUMN_DOES_NOT_EXIST
            }

            it("the geometry column is invalid") {

              // TODO
            }

            it("coordinates columns are invalid") {

            }

            it("coordinates columns are valid, but no wkid was defined") {

            }
          }
        }
      }
    }
  }
}
