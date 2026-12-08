package com.petremihai.storyboard.strategy;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Adauga o rezerva de 10% pentru neprevazute (practica uzuala in productie)
@Component
public class ContingencyCostStrategy implements CostStrategy {
    private static final BigDecimal FACTOR = new BigDecimal("1.10");

    @Override
    public String getName() { return "contingency"; }

    @Override
    public String getDescription() { return "Buget + 10% rezerva pentru neprevazute"; }

    @Override
    public BigDecimal apply(BigDecimal rawCost) {
        return rawCost.multiply(FACTOR).setScale(2, RoundingMode.HALF_UP);
    }
}
