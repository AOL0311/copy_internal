package com.example.cache;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Aspect
@Component
public class CacheableAspect {

  @Value("${spring.cache.enabled:true}")
  private boolean cacheEnabled;

  private final Map<String, Object> cacheStore = new ConcurrentHashMap<>();

  @Around("@annotation(cacheable)")
  public Object around(ProceedingJoinPoint joinPoint, Cacheable cacheable) throws Throwable {
    if (!cacheEnabled) {
      return joinPoint.proceed();
    }

    String cacheKey = buildCacheKey(joinPoint, cacheable);
    if (cacheStore.containsKey(cacheKey)) {
      Object cached = cacheStore.get(cacheKey);
      return cached == NullValue.INSTANCE ? null : cached;
    }

    Object result = joinPoint.proceed();
    cacheStore.put(cacheKey, result == null ? NullValue.INSTANCE : result);
    return result;
  }

  private String buildCacheKey(ProceedingJoinPoint joinPoint, Cacheable cacheable) {
    MethodSignature signature = (MethodSignature) joinPoint.getSignature();
    Method method = signature.getMethod();

    String region = cacheable.value().isBlank()
        ? signature.getDeclaringTypeName() + "." + method.getName()
        : cacheable.value();

    return region + "::" + Arrays.deepToString(joinPoint.getArgs());
  }

  private enum NullValue {
    INSTANCE
  }
}
