# osc-resume

오픈소스컨설팅 CI/CD 기술인터뷰 과제의 배포 대상 애플리케이션.
Spring Boot + Thymeleaf 로 만든 이력서 페이지다.

- 배포 설정: [osc-resume-deploy](https://github.com/hrllk/osc-resume-deploy)
- 파이프라인: GitHub webhook → Jenkins → Kaniko → GHCR → Argo CD

## 구조

이력서 내용은 코드가 아니라 [`src/main/resources/resume.yaml`](src/main/resources/resume.yaml)
한 파일에 있다. 그 파일을 도메인 모델로 읽어 Thymeleaf 로 렌더링한다.

```
resume.yaml ──> ResumeLoader ──> Resume/Experience/CareerPeriod ──> index.html
```

내용을 YAML 로 뺀 덕에 검증 대상이 생긴다. 기간 계산(재직 중 처리),
역순 정렬, 필수값 누락, 날짜 형식 오류가 전부 시험 대상이다.

## 로컬 실행

```bash
./gradlew bootRun          # http://localhost:8080
./gradlew test             # 29개
./gradlew bootJar && docker build -t osc-resume .
```

## 엔드포인트

| 경로 | 용도 |
|---|---|
| `/` | 이력서 페이지 |
| `/actuator/health/readiness` | 쿠버네티스 readiness 프로브 |
| `/actuator/health/liveness` | 쿠버네티스 liveness 프로브 |

## 연락처를 넣지 않은 이유

이 저장소는 public 이다. 이메일·전화·주소·생년월일은 `resume.yaml` 에 넣지 않는다.
공개 페이지에 두면 영구 수집 대상이 된다. 지원서에 이미 제출했고,
연락이 필요하면 GitHub 로 닿을 수 있다. 이 규칙은 시험으로 고정해 두었다
(`ResumeControllerTest.연락처가_노출되지_않는다`).
