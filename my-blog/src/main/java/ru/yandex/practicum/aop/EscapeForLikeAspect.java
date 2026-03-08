package ru.yandex.practicum.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

@Aspect
@Component
public class EscapeForLikeAspect {

    @Around("execution(* *(.., @EscapeForLike (*), ..))")
    public Object escapeLikeParameter(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        Method method = getMethodFromJoinPoint(joinPoint);
        Parameter[] parameters = method.getParameters();

        for (int i = 0; i < parameters.length; i++) {
            if (parameters[i].isAnnotationPresent(ru.yandex.practicum.annotations.EscapeForLike.class)
            && args[i] instanceof String) {
                args[i] = escapeForLike((String) args[i]);
            }
        }
        return joinPoint.proceed(args);
    }

    private Method getMethodFromJoinPoint(ProceedingJoinPoint joinPoint) {
        try {
            Class<?> clazz = joinPoint.getTarget().getClass();
            String methodName = joinPoint.getSignature().getName();
            Class<?>[] parameterTypes = ((MethodSignature) joinPoint.getSignature())
                    .getMethod().getParameterTypes();
            return clazz.getMethod(methodName, parameterTypes);
        } catch (NoSuchMethodException e) {
            throw new RuntimeException("Failed to get method from join point", e);
        }
    }

    private String escapeForLike(String pattern) {
        if (pattern == null) return null;

        return pattern
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");

    }
}
