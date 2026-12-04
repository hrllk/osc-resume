# 런타임만 담는 얇은 이미지다. jar 빌드는 이 안에서 하지 않는다.
#
# Jenkins agent pod 가 gradle 컨테이너에서 jar 를 만들고,
# kaniko 컨테이너가 그 결과물로 이 Dockerfile 을 빌드한다.
# 멀티스테이지로 안에서 gradle 을 돌리면 빌드마다 의존성을 다시 받아
# kaniko 캐시가 사실상 무효가 된다.
#
# 로컬에서 직접 만들려면: ./gradlew bootJar && docker build -t osc-resume .

FROM eclipse-temurin:21-jre-noble

# root 로 돌리지 않는다. Kaniko 로 빌드해 도커 소켓을 피한 것과 같은 이유다.
RUN groupadd --system --gid 10001 app \
 && useradd --system --uid 10001 --gid app --no-create-home app

WORKDIR /app
COPY --chown=app:app build/libs/*.jar /app/app.jar
USER app:app

EXPOSE 8080

# 컨테이너 안에서는 컨테이너 메모리 제한을 그대로 쓴다.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
