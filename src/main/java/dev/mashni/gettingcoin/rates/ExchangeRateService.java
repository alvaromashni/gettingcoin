package dev.mashni.gettingcoin.rates;

import dev.mashni.gettingcoin.rates.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExchangeRateService {

    private final ExchangeRateRepository repository;

    private static final List<String> SUPPORTED_CURRENCIES = List.of("EUR", "BRL", "GBP");
    private static final int DAYS_BACK = 7;

    // GET /rates/latest
    public List<LatestRateDTO> getLatestRates() {
        return SUPPORTED_CURRENCIES.stream()
                .map(currency -> repository.findTopByTargetCurrencyOrderByDateDesc(currency)
                        .map(rate -> new LatestRateDTO(
                                rate.getTargetCurrency(),
                                rate.getRate(),
                                rate.getDate()
                        ))
                        .orElseThrow(() -> new RuntimeException("Nenhum dado encontrado para: " + currency))
                )
                .collect(Collectors.toList());
    }

    // GET /rates/summary?currency=BRL
    public SummaryDTO getSummary(String currency) {
        validateCurrency(currency);
        LocalDate startDate = LocalDate.now().minusDays(DAYS_BACK);

        List<Object[]> results = repository.findSummaryByCurrency(currency.toUpperCase(), startDate);

        if (results.isEmpty() || results.get(0)[0] == null) {
            throw new RuntimeException("Nenhum dado encontrado para: " + currency);
        }

        Object[] row = results.get(0);
        return new SummaryDTO(
                currency.toUpperCase(),
                BigDecimal.valueOf((Double) row[0]).setScale(6, RoundingMode.HALF_UP),
                (BigDecimal) row[1],
                (BigDecimal) row[2],
                startDate,
                LocalDate.now()
        );
    }

    // GET /rates/compare?from=USD&to=BRL
    public List<ComparisonDTO> compare(String from, String to) {
        validateCurrency(from);
        validateCurrency(to);

        if (from.equalsIgnoreCase(to)) {
            throw new IllegalArgumentException("As moedas 'from' e 'to' devem ser diferentes");
        }

        LocalDate startDate = LocalDate.now().minusDays(DAYS_BACK);
        LocalDate endDate = LocalDate.now();

        List<ExchangeRate> rates = repository.findByTargetCurrencyInAndDateBetweenOrderByDateAsc(
                List.of(from.toUpperCase(), to.toUpperCase()),
                startDate,
                endDate
        );

        // agrupa por data para montar os pares
        Map<LocalDate, Map<String, BigDecimal>> byDate = rates.stream()
                .collect(Collectors.groupingBy(
                        ExchangeRate::getDate,
                        Collectors.toMap(ExchangeRate::getTargetCurrency, ExchangeRate::getRate)
                ));

        return byDate.entrySet().stream()
                .filter(e -> e.getValue().containsKey(from.toUpperCase())
                        && e.getValue().containsKey(to.toUpperCase()))
                .sorted(Map.Entry.comparingByKey())
                .map(e -> new ComparisonDTO(
                        e.getKey(),
                        from.toUpperCase(),
                        e.getValue().get(from.toUpperCase()),
                        to.toUpperCase(),
                        e.getValue().get(to.toUpperCase())
                ))
                .collect(Collectors.toList());
    }

    // GET /rates/variation?currency=EUR
    public List<DailyVariationDTO> getDailyVariation(String currency) {
        validateCurrency(currency);
        LocalDate startDate = LocalDate.now().minusDays(DAYS_BACK);

        List<ExchangeRate> rates = repository
                .findByTargetCurrencyAndDateGreaterThanEqualOrderByDateAsc(currency.toUpperCase(), startDate);

        if (rates.size() < 2) {
            throw new RuntimeException("Dados insuficientes para calcular variacao de: " + currency);
        }

        return java.util.stream.IntStream.range(1, rates.size())
                .mapToObj(i -> {
                    ExchangeRate hoje = rates.get(i);
                    ExchangeRate ontem = rates.get(i - 1);

                    BigDecimal variacao = BigDecimal.ZERO;
                    if (ontem.getRate().compareTo(BigDecimal.ZERO) != 0) {
                        variacao = hoje.getRate()
                                .subtract(ontem.getRate())
                                .divide(ontem.getRate(), 6, RoundingMode.HALF_UP)
                                .multiply(BigDecimal.valueOf(100))
                                .setScale(4, RoundingMode.HALF_UP);
                    }

                    return new DailyVariationDTO(
                            hoje.getDate(),
                            hoje.getTargetCurrency(),
                            hoje.getRate(),
                            variacao
                    );
                })
                .collect(Collectors.toList());
    }

    private void validateCurrency(String currency) {
        if (!SUPPORTED_CURRENCIES.contains(currency.toUpperCase())) {
            throw new IllegalArgumentException(
                    "Moeda nao suportada: " + currency.toUpperCase() +
                            ". Valores aceitos: " + SUPPORTED_CURRENCIES
            );
        }
    }

}
