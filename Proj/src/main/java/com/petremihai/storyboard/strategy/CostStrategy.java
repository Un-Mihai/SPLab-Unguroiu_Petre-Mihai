package com.petremihai.storyboard.strategy;

import java.math.BigDecimal;

// Sablonul Strategy: modul in care se calculeaza bugetul final
// din costurile brute ale cadrelor.
public interface CostStrategy {
    String getName();
    String getDescription();
    BigDecimal apply(BigDecimal rawCost);
}
