package org.jgitkins.resume.load;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.jgitkins.resume.domain.CareerPeriod;
import org.jgitkins.resume.domain.Experience;
import org.jgitkins.resume.domain.Resume;
import org.jgitkins.resume.domain.SkillGroup;

/**
 * resume.yaml 을 도메인으로 읽는다.
 *
 * <p>Jackson 으로 레코드에 직접 바인딩하지 않고 맵을 거쳐 손으로 옮긴다.
 * 그래야 "end_date 가 present" 같은 이 문서만의 규칙과 필수값 검사를
 * 도메인 생성자에서 한 번에 받을 수 있다.
 */
public class ResumeLoader {

    private static final String PRESENT = "present";
    private final ObjectMapper yaml = new ObjectMapper(new YAMLFactory());

    public Resume fromClasspath(String path) {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("이력서 파일을 찾을 수 없다: " + path);
            }
            return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException("이력서 파일을 읽지 못했다: " + path, e);
        }
    }

    public Resume parse(String content) {
        Raw raw;
        try {
            raw = yaml.readValue(content, Raw.class);
        } catch (IOException e) {
            throw new IllegalArgumentException("이력서 YAML 형식이 올바르지 않다: " + e.getMessage(), e);
        }
        if (raw == null) {
            throw new IllegalArgumentException("이력서 YAML 이 비어 있다");
        }
        return new Resume(
                raw.name,
                raw.headline,
                raw.summary,
                raw.experiences == null ? List.of() : raw.experiences.stream().map(ResumeLoader::toExperience).toList(),
                raw.skills == null ? List.of() : raw.skills.stream().map(s -> new SkillGroup(s.label, s.details)).toList(),
                raw.links == null ? List.of() : raw.links.stream().map(l -> new Resume.Link(l.label, l.url)).toList());
    }

    private static Experience toExperience(RawExperience raw) {
        return new Experience(
                raw.company,
                raw.position,
                new CareerPeriod(yearMonth(raw.company, "start_date", raw.startDate), endOf(raw)),
                raw.location,
                raw.summary,
                raw.highlights);
    }

    private static YearMonth endOf(RawExperience raw) {
        if (raw.endDate == null || raw.endDate.isBlank() || PRESENT.equalsIgnoreCase(raw.endDate.trim())) {
            return null;
        }
        return yearMonth(raw.company, "end_date", raw.endDate);
    }

    private static YearMonth yearMonth(String company, String field, String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("%s: %s 가 비어 있다".formatted(company, field));
        }
        try {
            return YearMonth.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "%s: %s 는 yyyy-MM 형식이어야 한다 (받은 값: %s)".formatted(company, field, value), e);
        }
    }

    // --- YAML 모양 그대로 받는 중간 타입. 검증은 도메인이 한다. ---

    static final class Raw {
        public String name;
        public String headline;
        public String summary;
        public List<RawExperience> experiences;
        public List<RawSkill> skills;
        public List<RawLink> links;
    }

    static final class RawExperience {
        public String company;
        public String position;

        @com.fasterxml.jackson.annotation.JsonProperty("start_date")
        public String startDate;

        @com.fasterxml.jackson.annotation.JsonProperty("end_date")
        public String endDate;

        public String location;
        public String summary;
        public List<String> highlights;
    }

    static final class RawSkill {
        public String label;
        public String details;
    }

    static final class RawLink {
        public String label;
        public String url;
    }
}
