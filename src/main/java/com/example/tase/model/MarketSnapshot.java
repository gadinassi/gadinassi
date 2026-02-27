package com.example.tase.model;

import java.math.BigDecimal;
import java.util.List;

public record MarketSnapshot(
        BigDecimal indexValue,
        List<DerivativeContract> derivatives,
        BigDecimal lowerBound,
        BigDecimal upperBound
) {
}
