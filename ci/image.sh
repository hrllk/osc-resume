#!/bin/sh
# 이미지를 만들어 GHCR 에 올린다. kaniko 컨테이너에서 돈다.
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
