#!/bin/bash
set -e # Exit immediately if a command exits with a non-zero status.
set -u # Treat unset variables as an error when substituting.

# Function to create a user and database if they don't exist
function create_user_and_database() {
    local database=$1
    local user=$2
    local password=$3
    echo "Creating user '$user' and database '$database'"
    psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "postgres" <<-EOSQL
        DO
        \$do\$
        BEGIN
           IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = '$user') THEN
              CREATE USER $user WITH LOGIN PASSWORD '$password' REPLICATION;
           END IF;
        END
        \$do\$;

        SELECT 'CREATE DATABASE $database WITH OWNER $user'
        WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = '$database')\gexec

        -- Ensure REPLICATION is granted even if the user existed
                ALTER USER $user WITH LOGIN REPLICATION;
EOSQL
}

echo "Granting REPLICATION permission to user ${POSTGRES_USER:-myuser}"
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "postgres" <<-EOSQL
    -- Ensure the user exists before altering (should be created by Docker entrypoint or this script)
    -- Grant the REPLICATION permission
    ALTER USER ${POSTGRES_USER:-myuser} WITH REPLICATION;

    -- Optional: grant CONNECT permission to specific databases for the Debezium user
    -- if it's not the owner or doesn't have global access already
    -- GRANT CONNECT ON DATABASE reservation_db TO ${POSTGRES_USER:-myuser};
    -- GRANT CONNECT ON DATABASE user_db TO ${POSTGRES_USER:-myuser};
    -- GRANT CONNECT ON DATABASE payment_db TO ${POSTGRES_USER:-myuser}; -- Replace with your PaymentService DB name

EOSQL


# Process the POSTGRES_MULTIPLE_DATABASES environment variable
if [ -n "${POSTGRES_MULTIPLE_DATABASES:-}" ]; then
    echo "Multiple database creation requested: $POSTGRES_MULTIPLE_DATABASES"
    for db_config in $(echo $POSTGRES_MULTIPLE_DATABASES | tr ',' ' '); do
        IFS=':' read -r db user password <<< "$db_config"
        create_user_and_database "$db" "$user" "$password"
    done
    echo "Multiple databases created"
fi

echo "init-multiple-databases.sh script finished."