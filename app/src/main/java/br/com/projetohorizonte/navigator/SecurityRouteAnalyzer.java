package br.com.projetohorizonte.navigator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Analyzes officially verified, geolocated occurrences around a planned route.
 *
 * This class deliberately does not fetch data. A source adapter must provide
 * records, source freshness, geographic coverage and a calibrated local baseline.
 * If any of those quality requirements are missing, the numeric risk score is
 * withheld rather than treating missing data as evidence of safety.
 */
final class SecurityRouteAnalyzer {
    static final long DAY_MS = 24L * 60L * 60L * 1000L;
    static final double DEFAULT_CORRIDOR_METERS = 300.0;

    enum EventType {
        THEFT, ROBBERY, ASSAULT, VEHICLE_THEFT, ACCIDENT, OTHER
    }

    static final class Point {
        final double latitude;
        final double longitude;

        Point(double latitude, double longitude) {
            this.latitude = latitude;
            this.longitude = longitude;
        }

        boolean isValid() {
            return latitude >= -90.0 && latitude <= 90.0
                    && longitude >= -180.0 && longitude <= 180.0;
        }
    }

    static final class Occurrence {
        final String sourceId;
        final String sourceName;
        final EventType type;
        final Point location;
        final double locationAccuracyMeters;
        final long occurredAtMillis;
        final long sourceUpdatedAtMillis;
        final boolean officiallyVerified;

        Occurrence(String sourceId, String sourceName, EventType type, Point location,
                   double locationAccuracyMeters, long occurredAtMillis,
                   long sourceUpdatedAtMillis, boolean officiallyVerified) {
            this.sourceId = sourceId == null ? "" : sourceId.trim();
            this.sourceName = sourceName == null ? "" : sourceName.trim();
            this.type = type == null ? EventType.OTHER : type;
            this.location = location;
            this.locationAccuracyMeters = locationAccuracyMeters;
            this.occurredAtMillis = occurredAtMillis;
            this.sourceUpdatedAtMillis = sourceUpdatedAtMillis;
            this.officiallyVerified = officiallyVerified;
        }
    }

    /** Calibrated baseline for the same geography, period and event definitions. */
    static final class Baseline {
        final double weightedEventsPerKm;
        final Map<EventType, Double> eventWeights;
        final String description;

        Baseline(double weightedEventsPerKm, Map<EventType, Double> eventWeights,
                 String description) {
            this.weightedEventsPerKm = weightedEventsPerKm;
            this.eventWeights = eventWeights == null
                    ? Collections.<EventType, Double>emptyMap()
                    : Collections.unmodifiableMap(new HashMap<>(eventWeights));
            this.description = description == null ? "" : description;
        }

        boolean isValid() {
            if (!(weightedEventsPerKm > 0.0) || eventWeights.isEmpty()) return false;
            for (Double weight : eventWeights.values()) {
                if (weight == null || !(weight >= 0.0) || Double.isInfinite(weight)
                        || Double.isNaN(weight)) return false;
            }
            return true;
        }
    }

    static final class Result {
        final boolean scoreAvailable;
        final int riskScore; // -1 means unavailable; never interpreted as zero risk.
        final int confidencePercent;
        final String status;
        final double routeLengthKm;
        final int totalOccurrences;
        final int last30Days;
        final int last90Days;
        final int last365Days;
        final Map<EventType, Integer> countsByType;
        final long sourceUpdatedAtMillis;
        final String baselineDescription;

        Result(boolean scoreAvailable, int riskScore, int confidencePercent, String status,
               double routeLengthKm, int totalOccurrences, int last30Days, int last90Days,
               int last365Days, Map<EventType, Integer> countsByType,
               long sourceUpdatedAtMillis, String baselineDescription) {
            this.scoreAvailable = scoreAvailable;
            this.riskScore = riskScore;
            this.confidencePercent = confidencePercent;
            this.status = status;
            this.routeLengthKm = routeLengthKm;
            this.totalOccurrences = totalOccurrences;
            this.last30Days = last30Days;
            this.last90Days = last90Days;
            this.last365Days = last365Days;
            this.countsByType = Collections.unmodifiableMap(new HashMap<>(countsByType));
            this.sourceUpdatedAtMillis = sourceUpdatedAtMillis;
            this.baselineDescription = baselineDescription;
        }
    }

    private SecurityRouteAnalyzer() { }

    static Result analyze(List<Point> route, List<Occurrence> input,
                          double corridorMeters, double sourceCoverageFraction,
                          long sourceUpdatedAtMillis, Baseline baseline, long nowMillis) {
        List<Point> validRoute = new ArrayList<>();
        if (route != null) {
            for (Point point : route) if (point != null && point.isValid()) validRoute.add(point);
        }

        double routeMeters = routeLengthMeters(validRoute);
        double safeCorridor = corridorMeters > 0.0 ? corridorMeters : DEFAULT_CORRIDOR_METERS;
        Map<EventType, Integer> counts = new HashMap<>();
        for (EventType type : EventType.values()) counts.put(type, 0);

        Set<String> seen = new HashSet<>();
        int total = 0, days30 = 0, days90 = 0, days365 = 0;
        double weightedRecentEvents = 0.0;

        if (validRoute.size() >= 2 && input != null) {
            for (Occurrence occurrence : input) {
                if (!isUsable(occurrence, nowMillis)) continue;
                String dedupeKey = occurrence.sourceName + "|" + occurrence.sourceId;
                if (!occurrence.sourceId.isEmpty() && !seen.add(dedupeKey)) continue;

                double distance = distanceToRouteMeters(occurrence.location, validRoute);
                double uncertainty = Math.max(0.0, Math.min(occurrence.locationAccuracyMeters, 1000.0));
                if (distance > safeCorridor + uncertainty) continue;

                total++;
                counts.put(occurrence.type, counts.get(occurrence.type) + 1);
                long age = Math.max(0L, nowMillis - occurrence.occurredAtMillis);
                if (age <= 30L * DAY_MS) days30++;
                if (age <= 90L * DAY_MS) days90++;
                if (age <= 365L * DAY_MS) {
                    days365++;
                    if (baseline != null) {
                        Double weight = baseline.eventWeights.get(occurrence.type);
                        if (weight != null) {
                            double recency = age <= 30L * DAY_MS ? 1.0
                                    : age <= 90L * DAY_MS ? 0.75 : 0.40;
                            weightedRecentEvents += weight * recency;
                        }
                    }
                }
            }
        }

        double coverage = Math.max(0.0, Math.min(1.0, sourceCoverageFraction));
        long sourceAge = sourceUpdatedAtMillis > 0L
                ? Math.max(0L, nowMillis - sourceUpdatedAtMillis) : Long.MAX_VALUE;
        boolean fresh = sourceAge <= 45L * DAY_MS;
        boolean enoughRoute = routeMeters >= 100.0;
        boolean validBaseline = baseline != null && baseline.isValid();
        boolean scoreAvailable = enoughRoute && coverage >= 0.75 && fresh && validBaseline;

        int score = -1;
        int confidence = 0;
        String status;
        if (scoreAvailable) {
            double observedRate = weightedRecentEvents / (routeMeters / 1000.0);
            score = (int) Math.round(Math.max(0.0, Math.min(100.0,
                    50.0 * observedRate / baseline.weightedEventsPerKm)));
            confidence = (int) Math.round(coverage * (fresh ? 1.0 : 0.0) * 100.0);
            status = "Índice preliminar calculado com dados oficiais, cobertura e referência válidas.";
        } else {
            List<String> missing = new ArrayList<>();
            if (!enoughRoute) missing.add("geometria de rota insuficiente");
            if (coverage < 0.75) missing.add("cobertura geográfica insuficiente");
            if (!fresh) missing.add("fonte desatualizada ou sem data");
            if (!validBaseline) missing.add("referência estatística calibrada indisponível");
            status = "Índice indisponível: " + join(missing) + ". Dados ausentes não significam risco zero.";
        }

        return new Result(scoreAvailable, score, confidence, status,
                routeMeters / 1000.0, total, days30, days90, days365, counts,
                sourceUpdatedAtMillis, validBaseline ? baseline.description : "");
    }

    private static boolean isUsable(Occurrence event, long nowMillis) {
        return event != null && event.officiallyVerified && event.location != null
                && event.location.isValid() && event.occurredAtMillis > 0L
                && event.occurredAtMillis <= nowMillis
                && event.sourceUpdatedAtMillis > 0L && !event.sourceName.isEmpty()
                && event.locationAccuracyMeters >= 0.0
                && !Double.isNaN(event.locationAccuracyMeters)
                && !Double.isInfinite(event.locationAccuracyMeters);
    }

    private static double routeLengthMeters(List<Point> points) {
        double total = 0.0;
        for (int i = 1; i < points.size(); i++) total += haversine(points.get(i - 1), points.get(i));
        return total;
    }

    private static double distanceToRouteMeters(Point point, List<Point> route) {
        double best = Double.MAX_VALUE;
        for (int i = 1; i < route.size(); i++) {
            Point a = route.get(i - 1), b = route.get(i);
            double latitudeScale = 111320.0;
            double longitudeScale = 111320.0 * Math.cos(Math.toRadians(point.latitude));
            double px = point.longitude * longitudeScale;
            double py = point.latitude * latitudeScale;
            double ax = a.longitude * longitudeScale, ay = a.latitude * latitudeScale;
            double bx = b.longitude * longitudeScale, by = b.latitude * latitudeScale;
            double dx = bx - ax, dy = by - ay;
            double lengthSquared = dx * dx + dy * dy;
            double t = lengthSquared == 0.0 ? 0.0
                    : ((px - ax) * dx + (py - ay) * dy) / lengthSquared;
            t = Math.max(0.0, Math.min(1.0, t));
            double ex = px - (ax + t * dx), ey = py - (ay + t * dy);
            best = Math.min(best, Math.sqrt(ex * ex + ey * ey));
        }
        return best;
    }

    private static double haversine(Point a, Point b) {
        double lat1 = Math.toRadians(a.latitude), lat2 = Math.toRadians(b.latitude);
        double dLat = lat2 - lat1, dLon = Math.toRadians(b.longitude - a.longitude);
        double h = Math.sin(dLat / 2.0) * Math.sin(dLat / 2.0)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLon / 2.0) * Math.sin(dLon / 2.0);
        return 6371000.0 * 2.0 * Math.atan2(Math.sqrt(h), Math.sqrt(Math.max(0.0, 1.0 - h)));
    }

    private static String join(List<String> parts) {
        if (parts.isEmpty()) return "requisitos de qualidade não atendidos";
        StringBuilder result = new StringBuilder();
        for (String part : parts) {
            if (result.length() > 0) result.append("; ");
            result.append(part);
        }
        return result.toString();
    }
}
