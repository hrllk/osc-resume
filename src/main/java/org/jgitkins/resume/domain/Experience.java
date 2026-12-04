package org.jgitkins.resume.domain;

import java.time.YearMonth;
import java.util.List;

public record Experience(
        String company,
        String position,
        CareerPeriod period,
        String location,
        String summary,
        List<String> highlights) {

    public Experience {
        if (company == null || company.isBlank()) {
            throw new IllegalArgumentException("회사명이 없다");
        }
        if (period == null) {
            throw new IllegalArgumentException(company + ": 재직 기간이 없다");
        }
        highlights = highlights == null ? List.of() : List.copyOf(highlights);
    }

    public String periodLabel() {
        String to = period.ongoing() ? "현재" : label(period.end());
        return label(period.start()) + " ~ " + to;
    }

    public String durationLabel(YearMonth today) {
        return period.describe(today);
    }

    private static String label(YearMonth ym) {
        return "%d.%02d".formatted(ym.getYear(), ym.getMonthValue());
    }
}
