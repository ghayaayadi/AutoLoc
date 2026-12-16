package tn.esprit.autoloc.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class ServiceLoggingAspect {

    private static final String SERVICE_METHODS =
            "execution(public * tn.esprit.autoloc.service.impl.*ServiceImpl.*(..))";

    @Before(SERVICE_METHODS)
    public void logBeforeServiceMethod(JoinPoint joinPoint) {
        log.info("Debut de la methode service : {}", joinPoint.getSignature().toShortString());
    }

    @Around(SERVICE_METHODS)
    public Object logServiceMethodDuration(ProceedingJoinPoint joinPoint) throws Throwable {
        long startNanos = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long durationMillis = (System.nanoTime() - startNanos) / 1_000_000;
            log.info("Duree de la methode service {} : {} ms",
                    joinPoint.getSignature().toShortString(), durationMillis);
        }
    }

    @AfterReturning(pointcut = SERVICE_METHODS, returning = "result")
    public void logServiceMethodSuccess(JoinPoint joinPoint, Object result) {
        String resultType = result == null ? "void" : result.getClass().getSimpleName();
        log.info("Succes de la methode service {} (type retour : {})",
                joinPoint.getSignature().toShortString(), resultType);
    }

    @AfterThrowing(pointcut = SERVICE_METHODS, throwing = "exception")
    public void logServiceMethodFailure(JoinPoint joinPoint, Throwable exception) {
        log.warn("Echec de la methode service {} (exception : {})",
                joinPoint.getSignature().toShortString(), exception.getClass().getSimpleName());
    }

    @After(SERVICE_METHODS)
    public void logAfterServiceMethod(JoinPoint joinPoint) {
        log.info("Fin de la methode service : {}", joinPoint.getSignature().toShortString());
    }
}
