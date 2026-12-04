package org.jgitkins.resume.web;

import java.time.Clock;
import java.time.YearMonth;
import org.jgitkins.resume.domain.Resume;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ResumeController {

    private final Resume resume;
    private final Clock clock;

    public ResumeController(Resume resume, Clock clock) {
        this.resume = resume;
        this.clock = clock;
    }

    @GetMapping("/")
    public String index(Model model) {
        YearMonth today = YearMonth.now(clock);
        model.addAttribute("resume", resume);
        model.addAttribute("experiences", resume.experiencesLatestFirst());
        model.addAttribute("totalCareer", resume.totalCareerLabel(today));
        model.addAttribute("today", today);
        return "index";
    }
}
