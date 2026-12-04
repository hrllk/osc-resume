package org.jgitkins.resume.domain;

public record SkillGroup(String label, String details) {

    public SkillGroup {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("기술 분류명이 없다");
        }
    }
}
