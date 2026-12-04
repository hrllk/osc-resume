package org.jgitkins.resume.load;

import org.jgitkins.resume.domain.Resume;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ResumeConfig {

    @Bean
    ResumeLoader resumeLoader() {
        return new ResumeLoader();
    }

    /**
     * 기동 시 한 번 읽는다. 파일이 깨져 있으면 여기서 기동이 실패한다.
     * 요청 때마다 읽으면 잘못된 이력서로 200 을 내보내게 된다.
     */
    @Bean
    Resume resume(ResumeLoader loader, @Value("${resume.path:resume.yaml}") String path) {
        return loader.fromClasspath(path);
    }
}
