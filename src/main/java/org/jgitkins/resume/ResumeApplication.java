package org.jgitkins.resume;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ResumeApplication {

    public static void main(String[] args) {
        SpringApplication.run(ResumeApplication.class, args);
    }

    /**
     * 기간 계산이 "지금"에 의존한다. 주입해야 시험이 날짜와 무관하게 결정적이 된다.
     */
    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }
}
