package com.example.tase.model;

import java.math.BigDecimal;

public record DerivativeContract(
        String symbol,
        String contractName,
        String optionType,
        BigDecimal strike,
        String expirationDate
) {
}
