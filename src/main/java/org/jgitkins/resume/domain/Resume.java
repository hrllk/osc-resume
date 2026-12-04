package org.jgitkins.resume.domain;

import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;

public record Resume(
        String name,
        String headline,
        String summary,
        List<Experience> experiences,
        List<SkillGroup> skills,
        List<Link> links) {

    public Resume {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("이름이 없다");
        }
        if (experiences == null || experiences.isEmpty()) {
            throw new IllegalArgumentException("경력이 하나도 없다");
        }
        experiences = List.copyOf(experiences);
        skills = skills == null ? List.of() : List.copyOf(skills);
        links = links == null ? List.of() : List.copyOf(links);
    }

    /** 최근 경력이 위로 온다. 재직 중(end=null)은 시작일이 같아도 항상 앞선다. */
    public List<Experience> experiencesLatestFirst() {
        return experiences.stream()
                .sorted(Comparator.comparing((Experience e) -> e.period().ongoing())
                        .thenComparing(e -> e.period().start())
                        .reversed())
                .toList();
    }

    /**
     * 전체 경력 개월 수. 구간을 단순히 더한다. 겹치는 구간은 중복으로 세므로
     * 동시 재직이 생기면 이 계산을 바꿔야 한다.
     */
    public int totalMonths(YearMonth today) {
        return experiences.stream().mapToInt(e -> e.period().months(today)).sum();
    }

    public String totalCareerLabel(YearMonth today) {
        return CareerPeriod.format(totalMonths(today));
    }

    public record Link(String label, String url) {}
}
