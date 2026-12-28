#!/bin/sh
# Applies the MySQL manifests. The data volume and the mysql-secret are kept as they are.
set -eu
cd "$(dirname "$0")"
sh kctl.sh get secret mysql-secret -n devops >/dev/null || { echo "Create mysql-secret first (it is not stored in Git)"; exit 1; }
for f in configmap pv pvc deployment service; do
    sh kctl.sh apply -f - < "mysql/$f.yaml"
done
sh kctl.sh rollout status deployment/mysql -n devops --timeout=240s
sh kctl.sh exec -n devops deploy/mysql -- sh -c 'mysqladmin ping -h 127.0.0.1 -u"$MYSQL_USER" -p"$MYSQL_PASSWORD"' 2>/dev/null
