package com.a306.osm.domain.tax.entity;

public enum TaxBracket {
    BRACKET_1(0, 1_000_000, 0.06, "소득세구간1"),
    BRACKET_2(1_001_000, 1_200_000, 0.10, "소득세구간2"),
    BRACKET_3(1_201_000, 1_400_000, 0.13, "소득세구간3"),
    BRACKET_4(1_401_000, 1_600_000, 0.15, "소득세구간4");

    private final int minIncome;
    private final int maxIncome;
    private final double taxRate;
    private final String displayName;

    TaxBracket(final int minIncome, final int maxIncome, final double taxRate, final String displayName) {
        this.minIncome = minIncome;
        this.maxIncome = maxIncome;
        this.taxRate = taxRate;
        this.displayName = displayName;
    }

    public int getMinIncome() {
        return minIncome;
    }

    public int getMaxIncome() {
        return maxIncome;
    }

    public double getTaxRate() {
        return taxRate;
    }

    public String getDisplayName() {
        return displayName;
    }
}
