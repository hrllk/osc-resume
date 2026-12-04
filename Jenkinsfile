// 파이프라인 정의. 파드 명세와 셸은 ci/ 에 있다.
pipeline {
  agent {
    kubernetes { yamlFile 'ci/agent-pod.yaml' }
  }

  options {
    disableConcurrentBuilds()   // 동시 빌드는 구버전 태그를 덮는다
    timestamps()
    timeout(time: 30, unit: 'MINUTES')
    buildDiscarder(logRotator(numToKeepStr: '30'))
  }

  triggers { githubPush() }

  environment {
    IMAGE       = 'ghcr.io/hrllk/osc-resume'
    SOURCE_REPO = 'https://github.com/hrllk/osc-resume.git'
    DEPLOY_REPO = 'github.com/hrllk/osc-resume-deploy.git'
    GHCR        = credentials('ghcr')         // 레지스트리 push 전용
    DEPLOY      = credentials('deploy-repo')  // 설정 저장소 쓰기 전용
  }

  stages {
    stage('Checkout') {
      steps {
        checkout scm
        script {
          env.GIT_SHA = sh(returnStdout: true, script: 'git rev-parse HEAD').trim()
          env.TAG     = 'sha-' + env.GIT_SHA.take(12)
        }
      }
    }

    stage('Test') {
      steps { container('gradle') { sh './gradlew test --no-daemon --console=plain' } }
      post  { always { junit 'build/test-results/test/*.xml' } }
    }

    stage('Package') {
      steps { container('gradle') { sh './gradlew bootJar --no-daemon --console=plain' } }
    }

    stage('Image') {
      steps { container('kaniko') { sh 'sh ci/image.sh' } }
    }

    stage('Promote') {
      steps { container('tools') { sh 'sh ci/promote.sh' } }
    }
  }

  post {
    success { echo "완료: ${env.IMAGE}:${env.TAG}  ->  https://cv.jgitkins.org" }
    cleanup { cleanWs() }
  }
}
