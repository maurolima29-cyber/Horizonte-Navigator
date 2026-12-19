package br.com.projetohorizonte.navigator;

import org.junit.Test;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;

import static org.junit.Assert.*;

public class SecurityRouteAnalyzerTest {
    private static final long NOW = 1_800_000_000_000L;

    private List<SecurityRouteAnalyzer.Point> route() {
        return Arrays.asList(
                new SecurityRouteAnalyzer.Point(0.0, 0.0),
                new SecurityRouteAnalyzer.Point(0.0, 0.01));
    }

    private SecurityRouteAnalyzer.Baseline baseline() {
        EnumMap<SecurityRouteAnalyzer.EventType, Double> weights =
                new EnumMap<>(SecurityRouteAnalyzer.EventType.class);
        weights.put(SecurityRouteAnalyzer.EventType.THEFT, 1.0);
        return new SecurityRouteAnalyzer.Baseline(1.0, weights, "baseline de teste");
    }

    private SecurityRouteAnalyzer.Occurrence event(String id, boolean verified,
                                                    double latitude, double longitude) {
        return new SecurityRouteAnalyzer.Occurrence(id, "fonte-teste",
                SecurityRouteAnalyzer.EventType.THEFT,
                new SecurityRouteAnalyzer.Point(latitude, longitude),
                5.0, NOW - 5L * SecurityRouteAnalyzer.DAY_MS,
                NOW - SecurityRouteAnalyzer.DAY_MS, verified);
    }

    @Test public void validFreshCoveredDataCanProducePreliminaryScore() {
        SecurityRouteAnalyzer.Result result = SecurityRouteAnalyzer.analyze(
                route(), Arrays.asList(event("a", true, 0.0005, 0.005)),
                100.0, 0.90, NOW - SecurityRouteAnalyzer.DAY_MS,
                baseline(), NOW);

        assertTrue(result.scoreAvailable);
        assertTrue(result.riskScore >= 0 && result.riskScore <= 100);
        assertEquals(1, result.totalOccurrences);
        assertEquals(1, result.last30Days);
    }

    @Test public void insufficientCoverageNeverLooksLikeZeroRisk() {
        SecurityRouteAnalyzer.Result result = SecurityRouteAnalyzer.analyze(
                route(), Arrays.asList(event("a", true, 0.0005, 0.005)),
                100.0, 0.50, NOW - SecurityRouteAnalyzer.DAY_MS,
                baseline(), NOW);

        assertFalse(result.scoreAvailable);
        assertEquals(-1, result.riskScore);
        assertTrue(result.status.contains("cobertura geográfica insuficiente"));
        assertTrue(result.status.contains("Dados ausentes não significam risco zero"));
    }

    @Test public void duplicateOfficialRecordsFromSameSourceAreCountedOnce() {
        SecurityRouteAnalyzer.Occurrence first = event("same-id", true, 0.0005, 0.005);
        SecurityRouteAnalyzer.Occurrence duplicate = event("same-id", true, 0.0005, 0.005);
        SecurityRouteAnalyzer.Result result = SecurityRouteAnalyzer.analyze(
                route(), Arrays.asList(first, duplicate), 100.0, 0.90,
                NOW - SecurityRouteAnalyzer.DAY_MS, baseline(), NOW);

        assertEquals(1, result.totalOccurrences);
    }

    @Test public void unverifiedAndOutOfCorridorRecordsAreIgnored() {
        SecurityRouteAnalyzer.Result result = SecurityRouteAnalyzer.analyze(
                route(), Arrays.asList(
                        event("unverified", false, 0.0005, 0.005),
                        event("far-away", true, 0.01, 0.005)),
                100.0, 0.90, NOW - SecurityRouteAnalyzer.DAY_MS,
                baseline(), NOW);

        assertEquals(0, result.totalOccurrences);
        assertEquals(0, result.countsByType.get(SecurityRouteAnalyzer.EventType.THEFT).intValue());
    }

    @Test public void staleSourceWithholdsNumericScore() {
        SecurityRouteAnalyzer.Result result = SecurityRouteAnalyzer.analyze(
                route(), Arrays.asList(event("a", true, 0.0005, 0.005)),
                100.0, 0.90, NOW - 46L * SecurityRouteAnalyzer.DAY_MS,
                baseline(), NOW);

        assertFalse(result.scoreAvailable);
        assertEquals(-1, result.riskScore);
        assertTrue(result.status.contains("fonte desatualizada"));
    }
}
