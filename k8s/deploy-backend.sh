#!/bin/sh
# Loads the image into Minikube and rolls it out. Usage: deploy-backend.sh <image>
set -eu
IMAGE="$1"
cd "$(dirname "$0")"
docker save "$IMAGE" | docker exec -i minikube docker load
for f in backend-configmap backend-service; do sh kctl.sh apply -f - < "$f.yaml"; done
sed "s#IMAGE_NAME#$IMAGE#" backend-deployment.yaml | sh kctl.sh apply -f -
if ! sh kctl.sh rollout status deployment/spring-backend -n devops --timeout=420s; then
    echo "Rollout failed, going back to the previous version"
    sh kctl.sh get pods -n devops
    sh kctl.sh rollout undo deployment/spring-backend -n devops
    exit 1
fi
