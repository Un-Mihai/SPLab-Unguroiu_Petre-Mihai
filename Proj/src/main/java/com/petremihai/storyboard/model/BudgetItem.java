package com.petremihai.storyboard.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

// Cost (EUR) asociat unui cadru: echipament, actori, locatie, ...
@Entity
@DiscriminatorValue("BUDGET")
public class BudgetItem extends ShotElement {
    private String description;
    private BigDecimal amount;

    protected BudgetItem() {}

    public BudgetItem(String description, BigDecimal amount) {
        this.description = description;
        this.amount = amount;
    }

    @Override
    public void accept(Visitor visitor) { visitor.visit(this); }

    public String getDescription() { return description; }
    public BigDecimal getAmount() { return amount; }
}
