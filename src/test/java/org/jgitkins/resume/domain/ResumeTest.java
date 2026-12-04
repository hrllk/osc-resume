package org.jgitkins.resume.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ResumeTest {

    private static final YearMonth TODAY = YearMonth.of(2026, 12);

    private static Experience job(String company, YearMonth start, YearMonth end) {
        return new Experience(company, "백엔드", new CareerPeriod(start, end), "서울", null, List.of());
    }

    @Test
    @DisplayName("최근 경력이 위로 온다")
    void 역순으로_정렬한다() {
        Resume resume = new Resume(
                "홍길동",
                null,
                null,
                List.of(
                        job("오래된곳", YearMonth.of(2015, 1), YearMonth.of(2018, 12)),
                        job("최근", YearMonth.of(2023, 6), null),
                        job("중간", YearMonth.of(2019, 4), YearMonth.of(2023, 2))),
                List.of(),
                List.of());

        assertThat(resume.experiencesLatestFirst())
                .extracting(Experience::company)
                .containsExactly("최근", "중간", "오래된곳");
    }

    @Test
    @DisplayName("재직 중은 시작일이 더 이르더라도 맨 위다")
    void 재직중이_항상_먼저다() {
        Resume resume = new Resume(
                "홍길동",
                null,
                null,
                List.of(
                        job("퇴사했지만 최근 시작", YearMonth.of(2025, 1), YearMonth.of(2025, 6)),
                        job("재직중", YearMonth.of(2020, 1), null)),
                List.of(),
                List.of());

        assertThat(resume.experiencesLatestFirst())
                .extracting(Experience::company)
                .containsExactly("재직중", "퇴사했지만 최근 시작");
    }

    @Test
    @DisplayName("전체 경력은 구간의 합이다")
    void 전체_경력을_합산한다() {
        Resume resume = new Resume(
                "홍길동",
                null,
                null,
                List.of(
                        job("A", YearMonth.of(2019, 4), YearMonth.of(2023, 2)), // 47
                        job("B", YearMonth.of(2023, 6), null)), // 43 (2026-12 기준)
                List.of(),
                List.of());

        assertThat(resume.totalMonths(TODAY)).isEqualTo(90);
        assertThat(resume.totalCareerLabel(TODAY)).isEqualTo("7년 6개월");
    }

    @Test
    void 기간_표시는_재직중을_현재로_적는다() {
        assertThat(job("A", YearMonth.of(2023, 6), null).periodLabel()).isEqualTo("2023.06 ~ 현재");
        assertThat(job("B", YearMonth.of(2019, 4), YearMonth.of(2023, 2)).periodLabel())
                .isEqualTo("2019.04 ~ 2023.02");
    }
}
