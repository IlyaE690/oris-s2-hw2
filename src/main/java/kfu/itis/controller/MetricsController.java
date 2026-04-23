package kfu.itis.controller;

import kfu.itis.aop.BenchmarkAspect;
import kfu.itis.aop.MetricAspect;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/metrics")
public class MetricsController {

    private final MetricAspect metricAspect;
    private final BenchmarkAspect benchmarkAspect;

    public MetricsController(MetricAspect metricAspect, BenchmarkAspect benchmarkAspect) {
        this.metricAspect = metricAspect;
        this.benchmarkAspect = benchmarkAspect;
    }

    @GetMapping("/success-failure")
    public Map<String, Object> getSuccessFailureStats() {
        Map<String, Object> result = new HashMap<>();
        metricAspect.getStats().forEach((method, stats) -> {
            Map<String, Long> methodStats = new HashMap<>();
            methodStats.put("success", stats.getSuccess());
            methodStats.put("failure", stats.getFailure());
            result.put(method, methodStats);
        });
        return result;
    }

    @GetMapping("/benchmark/all")
    public Map<String, Object> getAllBenchmarkStats() {
        Map<String, Object> result = new HashMap<>();
        benchmarkAspect.getAllTimes().forEach((method, times) -> {
            Map<String, Object> methodStats = new HashMap<>();
            methodStats.put("count", times.size());
            methodStats.put("minNs", times.stream().min(Long::compare).orElse(0L));
            methodStats.put("maxNs", times.stream().max(Long::compare).orElse(0L));
            methodStats.put("avgNs", times.stream().mapToLong(l -> l).average().orElse(0));
            methodStats.put("avgMs", times.stream().mapToLong(l -> l).average().orElse(0) / 1_000_000.0);
            result.put(method, methodStats);
        });
        return result;
    }

    @GetMapping("/benchmark/percentile")
    public Map<String, Object> getPercentile(
            @RequestParam String methodName,
            @RequestParam(defaultValue = "95") int percentile) {

        if (percentile < 0 || percentile > 100) {
            throw new IllegalArgumentException("Percentile must be between 0 and 100");
        }

        Long valueNs = benchmarkAspect.getPercentile(methodName, percentile);

        Map<String, Object> response = new HashMap<>();
        response.put("method", methodName);
        response.put("percentile", percentile);
        response.put("valueNs", valueNs);
        response.put("valueMs", valueNs != null ? valueNs / 1_000_000.0 : null);
        return response;
    }

    @GetMapping("/benchmark/percentiles")
    public Map<String, Object> getAllPercentiles(@RequestParam String methodName) {
        int[] percentiles = {25, 50, 75, 90, 95, 99};
        Map<String, Object> response = new HashMap<>();
        response.put("method", methodName);

        Map<String, Long> percentileValues = new HashMap<>();
        for (int p : percentiles) {
            Long value = benchmarkAspect.getPercentile(methodName, p);
            if (value != null) {
                percentileValues.put(p + "% (ns)", value);
                percentileValues.put(p + "% (ms)", value / 1_000_000);
            }
        }
        response.put("percentiles", percentileValues);

        List<Long> times = benchmarkAspect.getAllTimes().get(methodName);
        response.put("totalCalls", times != null ? times.size() : 0);

        return response;
    }
}
