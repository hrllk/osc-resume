#!/bin/sh
# 설정 저장소의 이미지 태그를 고쳐 커밋한다. tools 컨테이너에서 돈다.
# Argo CD 가 그 커밋을 보고 클러스터에 반영한다.
set -eu

# 내가 빌드한 커밋이 아직 main 의 끝인지 확인한다.
# 아니면 더 새 빌드가 이미 돌고 있다는 뜻이다. 덮어쓰면 구버전으로 되돌아간다.
# push 충돌로는 못 막는다. 늦은 빌드가 클론할 때 이미 최신 태그가 들어 있어
# rebase 가 깔끔하게 되고 충돌이 나지 않기 때문이다.
REMOTE_HEAD=$(git ls-remote "$SOURCE_REPO" refs/heads/main | cut -f1)
if [ "$REMOTE_HEAD" != "$GIT_SHA" ]; then
  echo "main 이 $REMOTE_HEAD 로 움직였다. 프로모션을 건너뛴다."
  exit 0
fi

rm -rf deploy-repo
git clone --depth 1 "https://${DEPLOY_USR}:${DEPLOY_PSW}@${DEPLOY_REPO}" deploy-repo

cd deploy-repo/overlays/prod
kustomize edit set image "${IMAGE}=${IMAGE}:${TAG}"
cd "$WORKSPACE/deploy-repo"

if git diff --quiet; then
  echo "태그가 이미 ${TAG} 다. 커밋할 것이 없다."
  exit 0
fi

git config user.email "jenkins@jgitkins.org"
git config user.name  "jenkins"
git add -A
git commit -m "deploy: osc-resume ${TAG} (source ${GIT_SHA}, build #${BUILD_NUMBER})"
git push origin main
echo "설정 저장소에 커밋했다. Argo CD 가 이 변경을 가져간다."
