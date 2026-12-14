#!/usr/bin/env bash

set -e

BACKUP_DIR="$HOME/DatabaseBackups/BookingPlatform"
TIMESTAMP=$(date +%Y%m%d_%H%M%S)
BACKUP_FILE="booking_${TIMESTAMP}.dump"

mkdir -p "$BACKUP_DIR"

echo "Creazione backup..."

sudo docker compose exec postgres sh -c \
'PGPASSWORD="$POSTGRES_PASSWORD" pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" -Fc -f /tmp/booking_backup.dump'

sudo docker compose cp postgres:/tmp/booking_backup.dump "$BACKUP_DIR/$BACKUP_FILE"

sudo docker compose exec postgres rm -f /tmp/booking_backup.dump

echo "Backup completato:"
echo "$BACKUP_DIR/$BACKUP_FILE"

ls -lh "$BACKUP_DIR/$BACKUP_FILE"
