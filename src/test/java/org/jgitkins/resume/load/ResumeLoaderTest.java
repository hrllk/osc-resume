package org.jgitkins.resume.load;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.YearMonth;
import org.jgitkins.resume.domain.Resume;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ResumeLoaderTest {

    private final ResumeLoader loader = new ResumeLoader();

    private static final String MINIMAL =
            """
            name: 홍길동
            experiences:
              - company: 가나다
                position: 백엔드
                start_date: 2020-01
                end_date: 2022-06
            """;

    @Test
    @DisplayName("실제 resume.yaml 이 읽히고 도메인 규칙을 통과한다")
    void 실제_파일을_읽는다() {
        Resume resume = loader.fromClasspath("resume.yaml");

        assertThat(resume.name()).isNotBlank();
        assertThat(resume.experiences()).isNotEmpty();
        assertThat(resume.skills()).isNotEmpty();
    }

    @Test
    @DisplayName("end_date 가 present 면 재직 중으로 읽는다")
    void present_는_재직중이다() {
        Resume resume = loader.parse(MINIMAL.replace("end_date: 2022-06", "end_date: present"));

        assertThat(resume.experiences().get(0).period().ongoing()).isTrue();
    }

    @Test
    @DisplayName("end_date 가 아예 없어도 재직 중으로 읽는다")
    void 생략도_재직중이다() {
        Resume resume = loader.parse(MINIMAL.replace("    end_date: 2022-06\n", ""));

        assertThat(resume.experiences().get(0).period().ongoing()).isTrue();
    }

    @Test
    void 연월을_정확히_읽는다() {
        Resume resume = loader.parse(MINIMAL);

        assertThat(resume.experiences().get(0).period().start()).isEqualTo(YearMonth.of(2020, 1));
        assertThat(resume.experiences().get(0).period().end()).isEqualTo(YearMonth.of(2022, 6));
    }

    @Test
    @DisplayName("이름이 없으면 기동이 실패해야 한다 - 빈 이력서로 200 을 내면 안 된다")
    void 이름이_없으면_거부한다() {
        assertThatThrownBy(() -> loader.parse(MINIMAL.replace("name: 홍길동", "headline: x")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("이름");
    }

    @Test
    void 경력이_없으면_거부한다() {
        assertThatThrownBy(() -> loader.parse("name: 홍길동"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("경력");
    }

    @Test
    @DisplayName("날짜 형식이 틀리면 어느 회사의 어느 항목인지 알려준다")
    void 잘못된_날짜는_위치를_알려준다() {
        assertThatThrownBy(() -> loader.parse(MINIMAL.replace("2020-01", "2020년 1월")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("가나다")
                .hasMessageContaining("start_date");
    }

    @Test
    void 빈_문서는_거부한다() {
        assertThatThrownBy(() -> loader.parse("")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 없는_파일은_거부한다() {
        assertThatThrownBy(() -> loader.fromClasspath("no-such-resume.yaml"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("찾을 수 없다");
    }
}
