// 파이프라인 전체를 이 파일 하나로 표현한다.
// 트리거 · 동시빌드 차단 · 빌드 파드 · 단계가 모두 여기 있다.
// Jenkins 의 JCasC 에는 "이 저장소에 Jenkinsfile 이 있다"는 부트스트랩만 남는다.

pipeline {
  agent {
    kubernetes {
      // defaultContainer 를 두지 않는다. checkout scm 은 git 이 있는
      // jnlp 에이전트 컨테이너에서 돌아야 한다. gradle 이미지에는 git 이 없다.
      // 운영 서비스(resale)와 노드를 공유한다.
      // 제한 없는 컨테이너는 BestEffort 가 되어 노드 메모리를 밀 수 있다.
      // 모든 컨테이너에 requests 와 limits 를 둔다.
      yaml '''
apiVersion: v1
kind: Pod
spec:
  securityContext:
    fsGroup: 1000
  containers:
    - name: gradle
      image: eclipse-temurin:21-jdk
      command: ["sleep"]
      args: ["infinity"]
      env:
        - name: GRADLE_USER_HOME
          value: /home/jenkins/agent/.gradle
      resources:
        requests: { cpu: "500m", memory: "1Gi" }
        limits:   { memory: "3Gi" }
    - name: kaniko
      image: gcr.io/kaniko-project/executor:debug
      # kaniko:debug 의 entrypoint 는 executor 다. 그대로 두면 파드가 바로 끝난다.
      command: ["/busybox/cat"]
      tty: true
      resources:
        requests: { cpu: "500m", memory: "1Gi" }
        limits:   { memory: "3Gi" }
      volumeMounts:
        - name: docker-config
          mountPath: /kaniko/.docker
    - name: tools
      image: alpine/k8s:1.31.0
      command: ["sleep"]
      args: ["infinity"]
      resources:
        requests: { cpu: "100m", memory: "256Mi" }
        limits:   { memory: "512Mi" }
  volumes:
    - name: docker-config
      emptyDir: {}
'''
    }
  }

  options {
    // 먼저 시작한 빌드가 늦게 끝나면 구버전 태그를 덮는다. 설정 저장소를 클론할 때
    // 이미 최신 태그가 들어 있어 push 충돌이 나지 않는다.
    // Argo CD 는 이 롤백을 Synced/Healthy 로 보고하므로 조용한 실패가 된다.
    disableConcurrentBuilds()
    timestamps()
    buildDiscarder(logRotator(numToKeepStr: '30'))
    timeout(time: 30, unit: 'MINUTES')
  }

  triggers {
    githubPush()
  }

  environment {
    IMAGE       = 'ghcr.io/hrllk/osc-resume'
    DEPLOY_REPO = 'github.com/hrllk/osc-resume-deploy.git'
    SOURCE_REPO = 'https://github.com/hrllk/osc-resume.git'
    GHCR        = credentials('ghcr')
  }

  stages {
    stage('Checkout') {
      steps {
        checkout scm
        script {
          env.GIT_SHA   = sh(returnStdout: true, script: 'git rev-parse HEAD').trim()
          env.SHORT_SHA = env.GIT_SHA.take(12)
          env.TAG       = 'sha-' + env.SHORT_SHA
          echo "빌드 대상 커밋: ${env.GIT_SHA}"
        }
      }
    }

    stage('Test') {
      steps {
        container('gradle') {
          sh './gradlew test --no-daemon --console=plain'
        }
      }
      post {
        always {
          junit testResults: 'build/test-results/test/*.xml', allowEmptyResults: false
        }
      }
    }

    stage('Package') {
      steps {
        container('gradle') {
          sh './gradlew bootJar --no-daemon --console=plain'
          sh 'ls -lh build/libs/'
        }
      }
    }

    stage('Image') {
      steps {
        container('kaniko') {
          sh '''
            set -eu
            AUTH=$(printf '%s:%s' "$GHCR_USR" "$GHCR_PSW" | base64 | tr -d '\n')
            printf '{"auths":{"ghcr.io":{"auth":"%s"}}}' "$AUTH" > /kaniko/.docker/config.json
            /kaniko/executor \
              --context "$PWD" \
              --dockerfile Dockerfile \
              --destination "${IMAGE}:${TAG}" \
              --cache=true \
              --cache-repo "${IMAGE}/cache" \
              --digest-file /tmp/digest
            echo "digest=$(cat /tmp/digest)"
          '''
          script {
            env.DIGEST = sh(returnStdout: true, script: 'cat /tmp/digest').trim()
          }
        }
      }
    }

    stage('Promote') {
      steps {
        container('tools') {
          sh '''
            set -eu

            # 내가 빌드한 커밋이 아직 main 의 끝인지 확인한다.
            # 아니면 더 새 빌드가 이미 돌고 있다는 뜻이다. 덮어쓰지 않는다.
            REMOTE_HEAD=$(git ls-remote "$SOURCE_REPO" refs/heads/main | cut -f1)
            if [ "$REMOTE_HEAD" != "$GIT_SHA" ]; then
              echo "main 이 $REMOTE_HEAD 로 움직였다. 내 커밋($GIT_SHA)은 더 이상 끝이 아니다."
              echo "프로모션을 건너뛴다. 최신 빌드가 반영한다."
              exit 0
            fi

            rm -rf deploy-repo
            git clone --depth 1 "https://${GHCR_USR}:${GHCR_PSW}@${DEPLOY_REPO}" deploy-repo
            cd deploy-repo/overlays/prod
            kustomize edit set image "${IMAGE}=${IMAGE}:${TAG}"

            cd "$WORKSPACE/deploy-repo"
            git config user.email "jenkins@jgitkins.org"
            git config user.name  "jenkins"
            if git diff --quiet; then
              echo "태그가 이미 ${TAG} 다. 커밋할 것이 없다."
              exit 0
            fi
            git add -A
            git commit -m "deploy: osc-resume ${TAG} (source ${GIT_SHA}, digest ${DIGEST}, build #${BUILD_NUMBER})"
            git push origin main
            echo "설정 저장소에 커밋했다. Argo CD 가 이 변경을 가져간다."
          '''
        }
      }
    }
  }

  post {
    success {
      echo "완료: ${env.IMAGE}:${env.TAG}  ->  https://cv.jgitkins.org"
    }
    cleanup {
      cleanWs()
    }
  }
}
