#!/bin/sh
# Builds the backend image inside Minikube and rolls it out. Usage: deploy-backend.sh <tag>
set -eu
TAG="$1"
cd "$(dirname "$0")/.."

kctl() {
    docker exec -i minikube sh -c 'exec /var/lib/minikube/binaries/v*/kubectl --kubeconfig=/etc/kubernetes/admin.conf "$@"' kubectl "$@"
}

rm -rf k8s/build && mkdir k8s/build
cp k8s/Dockerfile.backend k8s/build/Dockerfile
cp backend/target/backend-*.jar k8s/build/app.jar
tar -C k8s/build -c . | docker exec -i minikube docker build -t "spring-backend:$TAG" -

sed "s/IMAGE_TAG/$TAG/" k8s/backend-deployment.yaml | kctl apply -f -
if ! kctl rollout status deployment/spring-backend -n devops --timeout=360s; then
    echo "Rollout failed, going back to the previous version"
    kctl get pods -n devops
    kctl rollout undo deployment/spring-backend -n devops
    exit 1
fi
kctl get pods -n devops -o wide
curl -fsS --retry 5 --retry-delay 3 --retry-all-errors -m 20 -o /dev/null -w 'API HTTP %{http_code}\n' \
    "http://$(docker inspect -f '{{(index .NetworkSettings.Networks "minikube").IPAddress}}' minikube):30081/api/entreprise/all"
