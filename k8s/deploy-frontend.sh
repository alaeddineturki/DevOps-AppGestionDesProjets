#!/bin/sh
# Applies the frontend manifests. The image angular-frontend:1.0 is already in Minikube; it is not rebuilt here.
set -eu
cd "$(dirname "$0")"
for f in deployment service; do
    sh kctl.sh apply -f - < "frontend/$f.yaml"
done
sh kctl.sh rollout status deployment/frontend -n devops --timeout=300s
