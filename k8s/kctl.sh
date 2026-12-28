#!/bin/sh
# Runs kubectl inside the Minikube container, so Jenkins needs no kubeconfig.
exec docker exec -i minikube sh -c 'exec /var/lib/minikube/binaries/v*/kubectl --kubeconfig=/etc/kubernetes/admin.conf "$@"' kubectl "$@"
