package kfu.itis.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Aspect
@Component
public class BenchmarkAspect {

    private final ConcurrentHashMap<String, List<Long>> executionTimes = new ConcurrentHashMap<>();

    @Around("@annotation(Benchmark)")
    public Object measureTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long duration = System.nanoTime() - start;
            String methodName = getMethodName(joinPoint);
            executionTimes.computeIfAbsent(methodName, k -> Collections.synchronizedList(new ArrayList<>()))
                    .add(duration);
        }
    }

    private String getMethodName(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        return signature.getDeclaringType().getSimpleName() + "." + signature.getName();
    }

    public Map<String, List<Long>> getAllTimes() {
        return executionTimes;
    }

    public Long getPercentile(String methodName, int percentile) {
        List<Long> times = executionTimes.get(methodName);
        if (times == null || times.isEmpty()) {
            return null;
        }

        List<Long> sorted = times.stream().sorted().collect(Collectors.toList());
        int index = (int) Math.ceil(percentile / 100.0 * sorted.size()) - 1;
        index = Math.max(0, Math.min(index, sorted.size() - 1));
        return sorted.get(index);
    }
}
