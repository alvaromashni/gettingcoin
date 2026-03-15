package dev.mashni.gettingcoin.rates.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DailyVariationDTO(
        LocalDate date,
        String currency,
        BigDecimal rate,
        BigDecimal variationPercent
) {}
