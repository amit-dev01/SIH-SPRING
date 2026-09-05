package gov.in.ncpor.polaris.modules.stations.dto;

import java.time.Instant;

/**
 * Real-time meteorological and oceanographic telemetry payload for a polar station.
 */
public record StationTelemetry(
        double temperatureCelsius,
        double windSpeedKmh,
        String windDirection,
        double pressureHpa,
        double humidityPercent,
        double solarRadiationWm2,
        String weatherConditions,
        Instant recordedAt
) {}
