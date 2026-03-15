package dev.mashni.gettingcoin.rates;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long> {

    // cotacao mais recente de uma moeda especifica
    Optional<ExchangeRate> findTopByTargetCurrencyOrderByDateDesc(String targetCurrency);

    // historico de uma moeda ordenado por data
    List<ExchangeRate> findByTargetCurrencyOrderByDateAsc(String targetCurrency);

    // historico de uma moeda a partir de uma data
    List<ExchangeRate> findByTargetCurrencyAndDateGreaterThanEqualOrderByDateAsc(String targetCurrency, LocalDate startDate);

    // historico de duas moedas num periodo — usado no /compare
    List<ExchangeRate> findByTargetCurrencyInAndDateBetweenOrderByDateAsc(
            List<String> currencies,
            LocalDate startDate,
            LocalDate endDate
    );

    // media, min e max — JPQL porque envolve agregacao
    @Query("""
            SELECT AVG(e.rate), MIN(e.rate), MAX(e.rate)
            FROM ExchangeRate e
            WHERE e.targetCurrency = :currency
            AND e.date >= :startDate
            """)
    List<Object[]> findSummaryByCurrency(
            @Param("currency") String currency,
            @Param("startDate") LocalDate startDate
    );
}