package com.dappunq.aspect;

import com.dappunq.controller.QuoteControllerRest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

import java.security.Principal;
import java.time.OffsetDateTime;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Aspect
@Component
public class EndpointAuditAspect {
    private static final Logger AUDIT_LOG = LoggerFactory.getLogger(EndpointAuditAspect.class);
    private static final Set<String> SENSITIVE_KEYS = Set.of(
            "password", "contrasena", "token", "jwt", "apikey", "secret", "authorization"
    );

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Counter scrapingExecutions;

    public EndpointAuditAspect(MeterRegistry meterRegistry) {
        this.scrapingExecutions = meterRegistry.counter("dapp.scraping.executions.total");
    }

    @Pointcut("execution(public * com.dappunq.controller.*.*(..))")
    public void rootRestEndpoints() {
    }

    @Around("rootRestEndpoints()")
    public Object auditEndpoint(ProceedingJoinPoint joinPoint) throws Throwable {
        long startedAt = System.nanoTime();
        OffsetDateTime timestamp = OffsetDateTime.now();
        try {
            if (isEffectiveScrapeInvocation(joinPoint)) {
                scrapingExecutions.increment();
            }
            return joinPoint.proceed();
        } finally {
            long durationMs = Math.max(0L, (System.nanoTime() - startedAt) / 1_000_000L);
            try {
                String user = resolveUser();
                String operation = resolveOperation(joinPoint);
                Object parameters = resolveParameters(joinPoint);
                AUDIT_LOG.info("<{}, {}, {}, {}, {}>",
                        timestamp.toString(), user, operation, parameters, durationMs);
            } catch (RuntimeException | Error loggingFailure) {
                try {
                    AUDIT_LOG.info("<{}, {}, {}, [PARAMETROS NO DISPONIBLES], {}>",
                            timestamp, "anonymous", "operacion no disponible",
                            Math.max(0L, durationMs));
                } catch (RuntimeException | Error ignored) {
                    // Audit failures must never replace the endpoint result or exception.
                }
            }
        }
    }

    private String resolveUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) {
            return "anonymous";
        }
        String name = authentication.getName();
        return name == null || name.isBlank() ? "anonymous" : name;
    }

    private String resolveOperation(ProceedingJoinPoint joinPoint) {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            var request = attributes.getRequest();
            String method = request.getMethod();
            String uri = request.getRequestURI();
            if (method != null && uri != null) {
                return method + " " + uri;
            }
        }
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        return signature.getDeclaringType().getSimpleName() + "." + signature.getName();
    }

    private boolean isEffectiveScrapeInvocation(ProceedingJoinPoint joinPoint) {
        if (!(joinPoint.getSignature() instanceof MethodSignature signature)
                || signature.getDeclaringType() != QuoteControllerRest.class
                || !"scrape".equals(signature.getName())) {
            return false;
        }
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            var request = attributes.getRequest();
            return "POST".equalsIgnoreCase(request.getMethod())
                    && "/quotes/scrape".equals(request.getRequestURI());
        }
        return false;
    }

    private Object resolveParameters(ProceedingJoinPoint joinPoint) {
        try {
            Map<String, Object> parameters = new LinkedHashMap<>();
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            String[] names = signature.getParameterNames();
            Object[] arguments = joinPoint.getArgs();

            for (int i = 0; i < arguments.length; i++) {
                Object argument = arguments[i];
                if (isInfrastructureArgument(argument)) {
                    continue;
                }
                String name = i < names.length ? names[i] : "arg" + i;
                parameters.put(name, safeValue(argument));
            }

            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
                var request = attributes.getRequest();
                Map<String, String[]> queryParameters = request.getParameterMap();
                if (queryParameters != null && !queryParameters.isEmpty()) {
                    parameters.put("query", safeValue(queryParameters));
                }
            }
            return redactJson(objectMapper.valueToTree(parameters));
        } catch (RuntimeException | Error exception) {
            return "[PARAMETROS NO DISPONIBLES]";
        }
    }

    private boolean isInfrastructureArgument(Object argument) {
        return argument == null
                || argument instanceof ServletRequest
                || argument instanceof ServletResponse
                || argument instanceof BindingResult
                || argument instanceof Authentication
                || argument instanceof Principal;
    }

    private Object safeValue(Object value) {
        if (value == null || value instanceof String || value instanceof Number || value instanceof Boolean) {
            return value;
        }
        if (value instanceof Enum<?> enumValue) {
            return enumValue.name();
        }
        if (value.getClass().isArray()) {
            Object[] array = java.lang.reflect.Array.getLength(value) == 0
                    ? new Object[0]
                    : java.util.stream.IntStream.range(0, java.lang.reflect.Array.getLength(value))
                    .mapToObj(i -> java.lang.reflect.Array.get(value, i))
                    .toArray(Object[]::new);
            return array;
        }
        return value;
    }

    private JsonNode redactJson(JsonNode source) {
        if (source == null || source.isNull()) {
            return source;
        }
        if (source.isObject()) {
            ObjectNode result = objectMapper.createObjectNode();
            Iterator<Map.Entry<String, JsonNode>> fields = source.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                if (isSensitiveKey(field.getKey())) {
                    result.put(field.getKey(), "***");
                } else {
                    result.set(field.getKey(), redactJson(field.getValue()));
                }
            }
            return result;
        }
        if (source.isArray()) {
            ArrayNode result = objectMapper.createArrayNode();
            source.forEach(item -> result.add(redactJson(item)));
            return result;
        }
        return source;
    }

    private boolean isSensitiveKey(String key) {
        String normalized = key.toLowerCase(Locale.ROOT)
                .replace("á", "a")
                .replace("é", "e")
                .replace("í", "i")
                .replace("ó", "o")
                .replace("ú", "u")
                .replace("ü", "u")
                .replace("ñ", "n")
                .replaceAll("[^a-z0-9]", "");
        if (SENSITIVE_KEYS.contains(normalized) || "contrasena".equals(normalized)) {
            return true;
        }
        for (String sensitive : SENSITIVE_KEYS) {
            if (normalized.contains(sensitive)) {
                return true;
            }
        }
        return false;
    }
}
