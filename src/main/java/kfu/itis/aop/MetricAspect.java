package kfu.itis.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Aspect
@Component
public class MetricAspect {

    private final ConcurrentHashMap<String, MethodStats> stats = new ConcurrentHashMap<>();

    @AfterReturning("@annotation(Metric)")
    public void onSuccess(JoinPoint joinPoint) {
        String methodName = getMethodName(joinPoint);
        stats.computeIfAbsent(methodName, k -> new MethodStats()).success.incrementAndGet();
    }

    @AfterThrowing("@annotation(Metric)")
    public void onFailure(JoinPoint joinPoint) {
        String methodName = getMethodName(joinPoint);
        stats.computeIfAbsent(methodName, k -> new MethodStats()).failure.incrementAndGet();
    }

    private String getMethodName(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        return signature.getDeclaringType().getSimpleName() + "." + signature.getName();
    }

    public ConcurrentHashMap<String, MethodStats> getStats() {
        return stats;
    }

    public static class MethodStats {
        public final AtomicLong success = new AtomicLong(0);
        public final AtomicLong failure = new AtomicLong(0);

        public long getSuccess() {
            return success.get();
        }

        public long getFailure() {
            return failure.get();
        }
    }
}