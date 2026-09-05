package gov.in.ncpor.polaris.modules.map.dto;

import java.util.List;
import java.util.Map;

/**
 * Standard RFC 7946 GeoJSON representations for geospatial mapping and GIS visualization.
 */
public final class GeoJsonDto {

    private GeoJsonDto() {}

    public record GeoJsonGeometry(
            String type,
            List<Double> coordinates
    ) {
        public static GeoJsonGeometry point(double longitude, double latitude) {
            return new GeoJsonGeometry("Point", List.of(longitude, latitude));
        }
    }

    public record GeoJsonFeature(
            String type,
            String id,
            GeoJsonGeometry geometry,
            Map<String, Object> properties
    ) {
        public static GeoJsonFeature of(String id, double longitude, double latitude, Map<String, Object> properties) {
            return new GeoJsonFeature("Feature", id, GeoJsonGeometry.point(longitude, latitude), properties);
        }
    }

    public record GeoJsonFeatureCollection(
            String type,
            List<GeoJsonFeature> features
    ) {
        public static GeoJsonFeatureCollection of(List<GeoJsonFeature> features) {
            return new GeoJsonFeatureCollection("FeatureCollection", features);
        }
    }
}
