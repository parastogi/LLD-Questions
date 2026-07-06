package org.lld.flight.model;

import java.math.BigDecimal;

public class User {

    private final String userId;
    private final String name;
    private BigDecimal funds;

    public User(String userId, String name, BigDecimal funds) {
        this.userId = userId;
        this.name = name;
        this.funds = funds;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getFunds() {
        return funds;
    }

    public boolean canAfford(BigDecimal amount) {
        return funds.compareTo(amount) >= 0;
    }

    public void deduct(BigDecimal amount) {
        this.funds = this.funds.subtract(amount);
    }
}
