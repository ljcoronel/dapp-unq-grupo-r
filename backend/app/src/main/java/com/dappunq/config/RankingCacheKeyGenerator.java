package com.dappunq.config;

import com.dappunq.model.ranking.RankingFiltros;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component("rankingCacheKeyGenerator")
public class RankingCacheKeyGenerator implements KeyGenerator {

    @Override
    public Object generate(Object target, Method method, Object... params) {
        if (params.length == 0 || !(params[0] instanceof RankingFiltros(
            String liga, String equipo, String posicion, int pagina, int limite
        ))) {
            throw new IllegalArgumentException("RankingCacheKeyGenerator requiere RankingFiltros");
        }
        return "pagina=" + component(String.valueOf(pagina))
                + "|limite=" + component(String.valueOf(limite))
                + "|liga=" + component(liga)
                + "|equipo=" + component(equipo)
                + "|posicion=" + component(posicion);
    }

    private static String component(String value) {
        if (value == null) {
            return "<null>";
        }
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        return bytes.length + ":" + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
