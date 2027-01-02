package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.models.EsriGeometryType
import io.github.dejarol.arcgis.spark.connector.write.config.{GeometryConfig, WriteConfig}
import org.apache.spark.sql.types.DataTypes

/**
 * TODO
 */
case class InternalRowDecoderBuilderException private(
                                                       errorCode: InternalRowDecoderBuilderErrorCode,
                                                       message: String,
                                                       cause: Throwable
                                                     )
  extends RuntimeException(message, cause) {

}

object InternalRowDecoderBuilderException {

    final val NO_FEATURE_LAYER_FIELD_MATCHED_BY_NAME = ("EC_001", "NO_FEATURE_LAYER_FIELD_MATCHED_BY_NAME")
    final val NO_FEATURE_LAYER_FIELD_MATCHED_BY_NAME_AND_TYPE = ("EC_002", "NO_FEATURE_LAYER_FIELD_MATCHED_BY_NAME_AND_TYPE")
    final val GEOMETRY_COLUMN_DOES_NOT_EXIST = ("EC_003", "GEOMETRY_COLUMN_DOES_NOT_EXIST")
    final val INVALID_GEOMETRY_COLUMN_FOR_POINT_LAYER = ("EC_004", "INVALID_GEOMETRY_COLUMN_FOR_POINT_LAYER")
    final val INVALID_XY_COLUMN = ("EC_005", "INVALID_XY_COLUMN")
    final val MISSING_POINT_GEOMETRY_SETTINGS = ("EC_006", "MISSING_POINT_GEOMETRY_SETTINGS")

    /**
     * TODO
     * @param errorCode
     * @param label
     * @param causeMessageSupplier
     * @return
     */
    def apply(
               errorCode: InternalRowDecoderBuilderErrorCode,
               causeMessageSupplier: () => String
             ): InternalRowDecoderBuilderException = {

        val (code, label) = errorCode
        InternalRowDecoderBuilderException(
            errorCode,
            s"Cannot build internal row decoder. Error code: $code, message: $label. " +
              s"Look at the exception cause for more details",
            new IllegalStateException(
                causeMessageSupplier.apply()
            )
        )
    }

    def forNoFeatureLayerFieldMatchedByName(): InternalRowDecoderBuilderException = {

        InternalRowDecoderBuilderException(
            NO_FEATURE_LAYER_FIELD_MATCHED_BY_NAME,
            () => "None of the layer fields could be matched by name to any DataFrame field. " +
              "At least 1 layer field should match a DataFrame field by name"
        )
    }

    def forNoFeatureLayerFieldMatchedByNameAndType(): InternalRowDecoderBuilderException = {

        InternalRowDecoderBuilderException(
            NO_FEATURE_LAYER_FIELD_MATCHED_BY_NAME_AND_TYPE,
            () => "None of the layer fields could be fully matched to any DataFrame field. " +
              "At least 1 layer field should fully match with 1 DataFrame field " +
              "(i.e. it should match by name with 1 DataFrame field that has a compatible Spark datatype)"
        )
    }


    def forNonExistingGeometryColumn(columnName: String): InternalRowDecoderBuilderException = {

        InternalRowDecoderBuilderException(
            GEOMETRY_COLUMN_DOES_NOT_EXIST,
            () => f"Configured geometry column '$columnName' does not exist"
        )
    }

    def forInvalidPointGeometryColumn(columnName: String): InternalRowDecoderBuilderException = {

        InternalRowDecoderBuilderException(
            INVALID_GEOMETRY_COLUMN_FOR_POINT_LAYER,
            () => f"Field '$columnName' cannot be used as geometry column for layers of type '${EsriGeometryType.POINT.getAPIName}'. " +
              "The geometry column for this type of layers should be a struct " + "with 'x', 'y' and 'spatialReference' columns"
        )
    }

    def forNonEligibleXYColumn(name: String): InternalRowDecoderBuilderException = {

        InternalRowDecoderBuilderException(
           INVALID_XY_COLUMN,
            () => f"Field '$name' is not eligible for defining x or y coordinates. " +
              s"The field does not exist or its datatype is not a ${DataTypes.DoubleType}"
        )
    }

    def forMissingPointGeometrySettings(): InternalRowDecoderBuilderException = {

        val prefix = WriteConfig.GEOMETRY_PROPERTIES_PREFIX
        InternalRowDecoderBuilderException(
            MISSING_POINT_GEOMETRY_SETTINGS,
            () => f"When writing to a point layer and '${prefix + GeometryConfig.GEOMETRY_COLUMN_NAME_KEY}' is unset, " +
              f"all of the following options must be specified " +
              f"'${prefix + GeometryConfig.X_KEY}' (longitude column), " +
              f"'${prefix + GeometryConfig.Y_KEY}' (latitude column) and " +
              f"'${prefix + GeometryConfig.WKID_KEY}' (the geometry wkid). " +
              f"Please make sure to set all of these properties correctly"
        )
    }
}