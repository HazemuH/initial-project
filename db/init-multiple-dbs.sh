#!/bin/sh
set -e

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres <<-EOSQL
  CREATE DATABASE biomedilab_gateway;
  CREATE DATABASE biomedilab_core;
  CREATE DATABASE biomedilab_utility;
EOSQL

for DB in biomedilab_gateway biomedilab_core biomedilab_utility; do
  psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$DB" <<-EOSQL
    CREATE EXTENSION IF NOT EXISTS pgcrypto;
EOSQL
done 