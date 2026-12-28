#!/bin/sh
# Checks that the expected image is running and that the API and the frontend respond.
set -eu
IMAGE="$1"
cd "$(dirname "$0")"
sh kctl.sh get pods,svc -n devops -o wide
RUNNING=$(sh kctl.sh get deployment spring-backend -n devops -o 'jsonpath={.spec.template.spec.containers[0].image}')
[ "$RUNNING" = "$IMAGE" ] || { echo "Expected $IMAGE but $RUNNING is deployed"; exit 1; }
IP=$(docker inspect -f '{{(index .NetworkSettings.Networks "minikube").IPAddress}}' minikube)
for URL in "http://$IP:30081/api/entreprise/all" "http://$IP:30080/"; do
    curl -fsS --retry 8 --retry-delay 5 --retry-all-errors -m 30 -o /dev/null -w "$URL HTTP %{http_code}\n" "$URL"
done
sh kctl.sh logs -n devops deploy/spring-backend -c spring-backend --tail=10
