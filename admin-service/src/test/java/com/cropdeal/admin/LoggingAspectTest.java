package com.cropdeal.admin;

import com.cropdeal.admin.aop.LoggingAspect;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LoggingAspectTest {

    @Test
    void logAround_returnsResultAndDoesNotThrow() throws Throwable {
        LoggingAspect aspect = new LoggingAspect();
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);

        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.toShortString()).thenReturn("TestMethod()");
        when(joinPoint.getArgs()).thenReturn(new Object[]{"arg1"});
        when(joinPoint.proceed()).thenReturn("result");

        Object result = aspect.logAround(joinPoint);

        assertEquals("result", result);
        verify(joinPoint).proceed();
    }

    @Test
    void logAround_propagatesIllegalArgumentException() throws Throwable {
        LoggingAspect aspect = new LoggingAspect();
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);

        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.toShortString()).thenReturn("TestMethod()");
        when(joinPoint.getArgs()).thenReturn(new Object[]{"arg1"});
        when(joinPoint.proceed()).thenThrow(new IllegalArgumentException("bad input"));

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> aspect.logAround(joinPoint));
        assertEquals("bad input", thrown.getMessage());
    }

    @Test
    void logException_acceptsThrowableWithoutFailure() {
        LoggingAspect aspect = new LoggingAspect();
        JoinPoint joinPoint = mock(JoinPoint.class);

        when(joinPoint.getSignature()).thenReturn(mock(Signature.class));
        aspect.logException(joinPoint, new RuntimeException("boom"));
    }
}
