#!/usr/bin/env bash
set -euo pipefail
umask 077

config_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
secret_dir="$config_dir/.secrets"
mkdir -p "$secret_dir"

# Reuse credentials on rebuild so they still match the existing MySQL volume.
if [[ -s "$secret_dir/app.env" && -s "$secret_dir/mysql.env" ]]; then
  exit 0
fi
if [[ -e "$secret_dir/app.env" || -e "$secret_dir/mysql.env" ]]; then
  echo "Incomplete database credentials in .devcontainer/.secrets; restore both files from your backup before rebuilding." >&2
  exit 1
fi

db_password="$(openssl rand -hex 32)"
root_password="$(openssl rand -hex 32)"
printf 'SPRING_DATASOURCE_PASSWORD=%s\n' "$db_password" > "$secret_dir/app.env"
printf 'MYSQL_PASSWORD=%s\nMYSQL_ROOT_PASSWORD=%s\n' "$db_password" "$root_password" > "$secret_dir/mysql.env"
echo "Generated local database credentials (excluded from Git and Docker builds)."
