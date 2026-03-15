package dev.mashni.gettingcoin.rates.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SummaryDTO(
        String currency,
        BigDecimal average,
        BigDecimal min,
        BigDecimal max,
        LocalDate periodStart,
        LocalDate periodEnd
) {}