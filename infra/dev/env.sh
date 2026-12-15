#!/usr/bin/env bash
# Source after terraform apply: source infra/dev/env.sh
vacina_dev_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
export VACINA_DB_URL="$(terraform -chdir="$vacina_dev_dir" output -raw jdbc_url)" || return 1
export VACINA_DB_USER="vacina_app"
export VACINA_DB_PASSWORD="$(cat "$vacina_dev_dir/.secrets/app-password")" || return 1
[[ -n "$VACINA_DB_URL" && -n "$VACINA_DB_PASSWORD" ]] || return 1
unset vacina_dev_dir
