package com.example.tase.service;

import com.example.tase.client.TaseApiClient;
import com.example.tase.model.DerivativeContract;
import com.example.tase.model.MarketSnapshot;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
public class DerivativesService {

    private static final BigDecimal RANGE = BigDecimal.valueOf(100);

    private final TaseApiClient apiClient;

    public DerivativesService(TaseApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public MarketSnapshot loadContractsNearIndex() {
        BigDecimal indexValue = apiClient.fetchIndexValue();
        BigDecimal lowerBound = indexValue.subtract(RANGE);
        BigDecimal upperBound = indexValue.add(RANGE);

        List<DerivativeContract> inRange = apiClient.fetchDerivatives().stream()
                .filter(contract -> contract.strike() != null)
                .filter(contract -> contract.strike().compareTo(lowerBound) >= 0)
                .filter(contract -> contract.strike().compareTo(upperBound) <= 0)
                .sorted(Comparator.comparing(DerivativeContract::strike))
                .toList();

        return new MarketSnapshot(indexValue, inRange, lowerBound, upperBound);
    }
}
