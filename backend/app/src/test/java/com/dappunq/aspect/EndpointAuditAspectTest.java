package com.dappunq.aspect;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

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
    private final EndpointAuditAspect aspect = new EndpointAuditAspect();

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

    private String invokePrivate(String methodName) throws Exception {
        Method method = EndpointAuditAspect.class.getDeclaredMethod(methodName);
        method.setAccessible(true);
        return (String) method.invoke(aspect);
    }
}
