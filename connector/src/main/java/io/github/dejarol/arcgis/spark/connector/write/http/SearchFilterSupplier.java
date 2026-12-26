package io.github.dejarol.arcgis.spark.connector.write.http;

/**
 * Supplies an ArcGIS portal search filter string.
 *
 * @since 0.4.0
 */
@FunctionalInterface
public interface SearchFilterSupplier {

    /**
     * Returns the ArcGIS search filter.
     *
     * @return the filter string
     * @since 0.4.0
     */
    String get();
}
