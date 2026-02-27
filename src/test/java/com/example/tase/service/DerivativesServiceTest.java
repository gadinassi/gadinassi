package com.example.tase.service;

import com.example.tase.client.TaseApiClient;
import com.example.tase.model.DerivativeContract;
import com.example.tase.model.MarketSnapshot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DerivativesServiceTest {

    @Mock
    private TaseApiClient apiClient;

    @InjectMocks
    private DerivativesService service;

    @Test
    void loadContractsNearIndex_filtersToPlusMinusHundredPoints() {
        when(apiClient.fetchIndexValue()).thenReturn(BigDecimal.valueOf(2000));
        when(apiClient.fetchDerivatives()).thenReturn(List.of(
                new DerivativeContract("A", "Inside Lower", "C", BigDecimal.valueOf(1900), "2026-01-01"),
                new DerivativeContract("B", "Inside", "C", BigDecimal.valueOf(2050), "2026-01-01"),
                new DerivativeContract("C", "Outside", "P", BigDecimal.valueOf(2150), "2026-01-01")
        ));

        MarketSnapshot snapshot = service.loadContractsNearIndex();

        assertThat(snapshot.lowerBound()).isEqualByComparingTo("1900");
        assertThat(snapshot.upperBound()).isEqualByComparingTo("2100");
        assertThat(snapshot.derivatives()).extracting(DerivativeContract::symbol)
                .containsExactly("A", "B");
    }
}
