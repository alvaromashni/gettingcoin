package dev.mashni.gettingcoin.rates.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ComparisonDTO(
        LocalDate date,
        String fromCurrency,
        BigDecimal fromRate,
        String toCurrency,
        BigDecimal toRate
) {}
