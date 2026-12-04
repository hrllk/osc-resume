package org.jgitkins.resume.domain;

import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

/**
 * 경력 한 구간. {@code end} 가 null 이면 재직 중이다.
 *
 * <p>개월 수는 양 끝을 포함해 센다. 이력서에서 2019-04 ~ 2023-02 를 3년 11개월로
 * 적는 관행을 따른다. 포함하지 않으면 46개월이 되어 한 달이 사라진다.
 */
public record CareerPeriod(YearMonth start, YearMonth end) {

    public CareerPeriod {
        if (start == null) {
            throw new IllegalArgumentException("경력 시작 연월이 없다");
        }
        if (end != null && end.isBefore(start)) {
            throw new IllegalArgumentException("경력 종료가 시작보다 앞선다: " + start + " ~ " + end);
        }
    }

    public boolean ongoing() {
        return end == null;
    }

    /** 재직 중이면 {@code today} 까지로 센다. */
    public int months(YearMonth today) {
        YearMonth to = end != null ? end : today;
        if (to.isBefore(start)) {
            return 0;
        }
        return (int) ChronoUnit.MONTHS.between(start, to) + 1;
    }

    public String describe(YearMonth today) {
        return format(months(today));
    }

    /** 0개월은 "1개월 미만", 12의 배수는 개월을 떼고 "N년" 으로 적는다. */
    public static String format(int totalMonths) {
        if (totalMonths <= 0) {
            return "1개월 미만";
        }
        int years = totalMonths / 12;
        int months = totalMonths % 12;
        if (years == 0) {
            return months + "개월";
        }
        if (months == 0) {
            return years + "년";
        }
        return years + "년 " + months + "개월";
    }
}
