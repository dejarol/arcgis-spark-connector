package io.github.dejarol.arcgis.spark.connector.core;

/**
 * TODO
 * @param <T>
 */
@FunctionalInterface
public interface BuilderOf<T> {

    T build();
}
