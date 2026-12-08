package com.petremihai.storyboard.strategy;

import org.springframework.stereotype.Component;

import java.util.List;

// Spring injecteaza automat toate implementarile CostStrategy;
// aici o alegem pe cea ceruta dupa nume.
@Component
public class CostStrategyResolver {
    private final List<CostStrategy> strategies;

    public CostStrategyResolver(List<CostStrategy> strategies) {
        this.strategies = strategies;
    }

    public CostStrategy resolve(String name) {
        String wanted = (name == null || name.isBlank()) ? "raw" : name;
        return strategies.stream()
                .filter(s -> s.getName().equalsIgnoreCase(wanted))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("unknown cost strategy: " + name));
    }

    public List<CostStrategy> getAll() {
        return strategies;
    }
}
