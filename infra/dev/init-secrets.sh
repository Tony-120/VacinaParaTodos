#!/usr/bin/env bash
# Create unique local development credentials; never print them.
set -euo pipefail
umask 077
cd "$(dirname "${BASH_SOURCE[0]}")"
mkdir -p .secrets
chmod 700 .secrets
for name in root-password app-password; do
  if [[ ! -e ".secrets/$name" ]]; then
    (set -o noclobber; openssl rand -hex 32 > ".secrets/$name")
  fi
  if [[ ! -s ".secrets/$name" ]]; then
    echo "Missing or empty development secret: $name" >&2
    exit 1
  fi
  chmod 600 ".secrets/$name"
done
echo "Local development credentials are ready."
