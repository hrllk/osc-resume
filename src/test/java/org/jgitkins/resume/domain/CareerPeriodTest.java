package org.jgitkins.resume.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.YearMonth;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CareerPeriodTest {

    private static final YearMonth TODAY = YearMonth.of(2026, 12);

    @Test
    @DisplayName("기간은 양 끝을 포함해 센다 - 이력서 관행")
    void 기간은_양끝을_포함한다() {
        // 2019-04 ~ 2023-02 는 사이 간격이 46개월이지만 이력서는 47개월로 적는다.
        // 포함하지 않으면 입사월이 사라진다.
        CareerPeriod period = new CareerPeriod(YearMonth.of(2019, 4), YearMonth.of(2023, 2));

        assertThat(period.months(TODAY)).isEqualTo(47);
        assertThat(period.describe(TODAY)).isEqualTo("3년 11개월");
    }

    @Test
    @DisplayName("같은 달에 입퇴사해도 1개월이다")
    void 같은_달은_1개월() {
        CareerPeriod period = new CareerPeriod(YearMonth.of(2024, 5), YearMonth.of(2024, 5));

        assertThat(period.months(TODAY)).isEqualTo(1);
        assertThat(period.describe(TODAY)).isEqualTo("1개월");
    }

    @Test
    @DisplayName("end 가 없으면 재직 중이고 오늘까지 센다")
    void 재직중은_오늘까지_센다() {
        CareerPeriod period = new CareerPeriod(YearMonth.of(2023, 6), null);

        assertThat(period.ongoing()).isTrue();
        assertThat(period.months(TODAY)).isEqualTo(43);
        assertThat(period.months(YearMonth.of(2027, 6))).isEqualTo(49);
    }

    @Test
    @DisplayName("재직 중인데 오늘이 시작보다 앞서면 0 이다 - 음수가 나오면 안 된다")
    void 미래_시작은_음수가_아니다() {
        CareerPeriod period = new CareerPeriod(YearMonth.of(2030, 1), null);

        assertThat(period.months(TODAY)).isZero();
        assertThat(period.describe(TODAY)).isEqualTo("1개월 미만");
    }

    @ParameterizedTest(name = "{0}개월 -> {1}")
    @CsvSource({"1,1개월", "11,11개월", "12,1년", "13,1년 1개월", "24,2년", "47,3년 11개월", "90,7년 6개월"})
    @DisplayName("12의 배수는 개월을 떼고 적는다")
    void 기간_표기(int months, String expected) {
        assertThat(CareerPeriod.format(months)).isEqualTo(expected);
    }

    @Test
    void 시작이_없으면_거부한다() {
        assertThatThrownBy(() -> new CareerPeriod(null, TODAY))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("시작");
    }

    @Test
    void 종료가_시작보다_앞서면_거부한다() {
        assertThatThrownBy(() -> new CareerPeriod(YearMonth.of(2023, 5), YearMonth.of(2023, 4)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("앞선");
    }
}
