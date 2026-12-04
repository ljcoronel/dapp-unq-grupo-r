package com.dappunq.aspect;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import com.dappunq.controller.QuoteControllerRest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EndpointAuditAspectTest {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();
    private final EndpointAuditAspect aspect = new EndpointAuditAspect(meterRegistry);

    @Test
    void shouldResolveAuthenticatedAndAnonymousUsers() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "lucas", "credential", List.of(new SimpleGrantedAuthority("ROLE_USER"))
                )
        );
        assertEquals("lucas", invokePrivate("resolveUser"));

        var anonymous = new AnonymousAuthenticationToken(
                "key", "anonymous", List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS"))
        );
        SecurityContextHolder.getContext().setAuthentication(anonymous);
        assertEquals("anonymous", invokePrivate("resolveUser"));
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldRedactNestedSensitiveValues() throws Exception {
        JsonNode source = objectMapper.valueToTree(Map.of(
                "password", "centinela",
                "nested", Map.of("contraseña", "secreto", "token", "jwt-value"),
                "items", List.of(Map.of("apiKey", "clave"))
        ));

        Method method = EndpointAuditAspect.class.getDeclaredMethod("redactJson", JsonNode.class);
        method.setAccessible(true);
        JsonNode redacted = (JsonNode) method.invoke(aspect, source);

        assertEquals("***", redacted.path("password").asText());
        assertEquals("***", redacted.path("nested").path("contraseña").asText());
        assertEquals("***", redacted.path("nested").path("token").asText());
        assertEquals("***", redacted.path("items").get(0).path("apiKey").asText());
        assertFalse(redacted.toString().contains("centinela"));
        assertFalse(redacted.toString().contains("secreto"));
    }

    @Test
    void shouldPreserveAndRethrowOriginalException() throws Throwable {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        MethodSignature signature = mock(MethodSignature.class);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getParameterNames()).thenReturn(new String[]{"nombre"});
        when(joinPoint.getArgs()).thenReturn(new Object[]{"usuario"});
        when(signature.getDeclaringType()).thenReturn(EndpointAuditAspectTest.class);
        when(signature.getName()).thenReturn("ejecutar");
        RuntimeException original = new RuntimeException("fallo original");
        when(joinPoint.proceed()).thenThrow(original);

        try {
            aspect.auditEndpoint(joinPoint);
        } catch (RuntimeException thrown) {
            assertTrue(thrown == original);
            verify(joinPoint).proceed();
            return;
        }
        throw new AssertionError("La excepcion original no fue propagada");
    }

    @Test
    void shouldIncrementScrapingCounterExactlyOnceBeforeEffectiveScrape() throws Throwable {
        ProceedingJoinPoint joinPoint = scrapeJoinPoint();
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/quotes/scrape");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        aspect.auditEndpoint(joinPoint);

        assertEquals(1.0d, meterRegistry.counter("dapp.scraping.executions.total").count());
        verify(joinPoint).proceed();
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void shouldNotIncrementScrapingCounterForAnotherRoute() throws Throwable {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        MethodSignature signature = mock(MethodSignature.class);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getDeclaringType()).thenReturn(EndpointAuditAspectTest.class);
        when(signature.getName()).thenReturn("other");
        when(joinPoint.proceed()).thenReturn(null);

        aspect.auditEndpoint(joinPoint);

        assertEquals(0.0d, meterRegistry.counter("dapp.scraping.executions.total").count());
    }

    @Test
    void shouldKeepScrapingCounterIncrementAfterDownstreamFailure() throws Throwable {
        ProceedingJoinPoint joinPoint = scrapeJoinPoint();
        RuntimeException failure = new RuntimeException("fallo downstream");
        when(joinPoint.proceed()).thenThrow(failure);
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/quotes/scrape");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        try {
            aspect.auditEndpoint(joinPoint);
        } catch (RuntimeException thrown) {
            assertTrue(thrown == failure);
        }

        assertEquals(1.0d, meterRegistry.counter("dapp.scraping.executions.total").count());
        RequestContextHolder.resetRequestAttributes();
    }

    private ProceedingJoinPoint scrapeJoinPoint() {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        MethodSignature signature = mock(MethodSignature.class);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getDeclaringType()).thenReturn(QuoteControllerRest.class);
        when(signature.getName()).thenReturn("scrape");
        when(signature.getParameterNames()).thenReturn(new String[]{"numberOfPlayers"});
        when(joinPoint.getArgs()).thenReturn(new Object[]{50});
        try {
            when(joinPoint.proceed()).thenReturn(null);
        } catch (Throwable ignored) {
            throw new AssertionError("No deberia ocurrir");
        }
        return joinPoint;
    }

    private String invokePrivate(String methodName) throws Exception {
        Method method = EndpointAuditAspect.class.getDeclaredMethod(methodName);
        method.setAccessible(true);
        return (String) method.invoke(aspect);
    }
}
