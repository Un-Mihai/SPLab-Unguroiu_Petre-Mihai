package com.petremihai.storyboard.strategy;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class RawCostStrategy implements CostStrategy {
    @Override
    public String getName() { return "raw"; }

    @Override
    public String getDescription() { return "Buget brut (suma costurilor)"; }

    @Override
    public BigDecimal apply(BigDecimal rawCost) {
        return rawCost.setScale(2, RoundingMode.HALF_UP);
    }
}
