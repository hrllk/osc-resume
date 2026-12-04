package org.jgitkins.resume.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ResumeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("루트가 응답한다 - 안내 페이지가 없으면 심사자가 빈 화면을 본다")
    void 루트가_200_이다() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
    }

    // 정적 리소스 본문은 MockMvc 가 채우지 않는다. 파일을 직접 읽어 검사한다.
    @Test
    @DisplayName("안내 페이지가 이력서로 가는 링크를 가진다 - 없으면 심사자가 이력서를 못 찾는다")
    void 안내_페이지가_이력서를_가리킨다() throws Exception {
        String page = landingPage();

        org.assertj.core.api.Assertions.assertThat(page)
                .contains("RESUME CI/CD FLOW DEMO")
                .contains("href=\"/resume\"");
    }

    private String landingPage() throws Exception {
        try (var in = getClass().getResourceAsStream("/static/index.html")) {
            org.assertj.core.api.Assertions.assertThat(in).as("static/index.html").isNotNull();
            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    @Test
    @DisplayName("이력서가 렌더링된다")
    void 이력서가_200_이고_이름이_들어있다() throws Exception {
        mockMvc.perform(get("/resume"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/html"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("김휘령")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("오케스트로")));
    }

    @Test
    @DisplayName("재직 중 회사는 현재로 표시된다 - 하드코딩된 날짜가 아니다")
    void 재직중이_현재로_표시된다() throws Exception {
        mockMvc.perform(get("/resume"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("2023.06 ~ 현재")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("재직 중")));
    }

    @Test
    @DisplayName("공개 저장소다. 연락처가 페이지에 새어 나오면 안 된다")
    void 연락처가_노출되지_않는다() throws Exception {
        String body = mockMvc.perform(get("/resume")).andReturn().getResponse().getContentAsString();

        org.assertj.core.api.Assertions.assertThat(body)
                .doesNotContain("@okestro.com")
                .doesNotContain("@gmail.com")
                .doesNotContainPattern("01[016789]-?\\d{3,4}-?\\d{4}");
    }

    @Test
    @DisplayName("안내 페이지에도 연락처가 없어야 한다")
    void 안내_페이지에_연락처가_없다() throws Exception {
        org.assertj.core.api.Assertions.assertThat(landingPage())
                .doesNotContain("@okestro.com")
                .doesNotContain("@gmail.com")
                .doesNotContainPattern("01[016789]-?\\d{3,4}-?\\d{4}");
    }

    @Test
    @DisplayName("readiness 프로브가 응답한다 - 없으면 롤아웃이 준비 안 된 파드로 트래픽을 보낸다")
    void readiness_프로브가_UP_이다() throws Exception {
        mockMvc.perform(get("/actuator/health/readiness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void liveness_프로브가_UP_이다() throws Exception {
        mockMvc.perform(get("/actuator/health/liveness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
