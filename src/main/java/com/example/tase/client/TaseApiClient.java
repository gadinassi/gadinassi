package com.example.tase.client;

import com.example.tase.config.TaseApiProperties;
import com.example.tase.model.DerivativeContract;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class TaseApiClient {

    private final RestClient restClient;
    private final TaseApiProperties properties;

    public TaseApiClient(RestClient taseRestClient, TaseApiProperties properties) {
        this.restClient = taseRestClient;
        this.properties = properties;
    }

    public BigDecimal fetchIndexValue() {
        Map<String, Object> response = restClient.get()
                .uri(uriBuilder -> uriBuilder.path(properties.indexPath())
                        .queryParamIfPresent("indexCode", optional(properties.indexCode()))
                        .build())
                .retrieve()
                .body(Map.class);

        if (response == null) {
            throw new IllegalStateException("TASE index response is empty");
        }

        Object indexValue = extractField(response, properties.indexValueField(), "indexValue", "last", "value", "index");
        return toBigDecimal(indexValue);
    }

    public List<DerivativeContract> fetchDerivatives() {
        Object body = restClient.get()
                .uri(properties.derivativesPath())
                .retrieve()
                .body(Object.class);

        List<Map<String, Object>> rows = normalizeRows(body);
        List<DerivativeContract> contracts = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            BigDecimal strike = toBigDecimal(extractField(row, properties.strikeField(), "strike", "exercisePrice", "strikePrice"));
            contracts.add(new DerivativeContract(
                    toStringValue(extractField(row, properties.symbolField(), "symbol", "securityNo", "id")),
                    toStringValue(extractField(row, properties.contractNameField(), "name", "contractName", "seriesName")),
                    toStringValue(extractField(row, properties.optionTypeField(), "optionType", "type", "putCall")),
                    strike,
                    toStringValue(extractField(row, properties.expirationField(), "expiryDate", "expirationDate", "maturityDate"))
            ));
        }
        return contracts;
    }

    private static java.util.Optional<String> optional(String value) {
        return value == null || value.isBlank() ? java.util.Optional.empty() : java.util.Optional.of(value);
    }

    private static List<Map<String, Object>> normalizeRows(Object body) {
        if (body instanceof List<?> list) {
            return list.stream().filter(Map.class::isInstance).map(item -> (Map<String, Object>) item).toList();
        }
        if (body instanceof Map<?, ?> map) {
            Object data = ((Map<?, ?>) map).get("data");
            if (data instanceof List<?> dataList) {
                return dataList.stream().filter(Map.class::isInstance).map(item -> (Map<String, Object>) item).toList();
            }
        }
        return List.of();
    }

    private static Object extractField(Map<String, Object> source, String configuredName, String... fallbacks) {
        if (configuredName != null && !configuredName.isBlank() && source.containsKey(configuredName)) {
            return source.get(configuredName);
        }
        for (String key : fallbacks) {
            if (source.containsKey(key)) {
                return source.get(key);
            }
        }
        return null;
    }

    private static BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }
        String normalized = value.toString().replace(",", "").trim();
        if (normalized.isBlank()) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(normalized);
    }

    private static String toStringValue(Object value) {
        return Objects.toString(value, "");
    }
}
