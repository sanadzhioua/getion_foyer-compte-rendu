package com.example.getion_foyer.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ReservationExecutionTimeAspect {
    private static final Logger LOGGER =
            LoggerFactory.getLogger(ReservationExecutionTimeAspect.class);

    @Around("execution(* com.example.getion_foyer.services.ReservationService.ajouterReservation(..))")
    public Object measureAjouterReservation(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            return joinPoint.proceed();
        } finally {
            long duration = System.currentTimeMillis() - start;
            LOGGER.info("Temps d'exécution de ajouterReservation : {} ms", duration);
        }
    }
}
