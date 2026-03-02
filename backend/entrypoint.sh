#!/bin/sh

# 1. Start User Service (Uses H2 - Default config is fine)
echo "Starting User Service..."
java -jar /app/user-service.jar &

# 2. Start Clinical Service (Connects to Clinical DB)
# We pass the DB connection string directly here to avoid conflicts
echo "Starting Clinical Monitoring Service..."
java -Dspring.data.mongodb.uri=mongodb://admin:admin@mongodb:27017/clinical_db?authSource=admin -jar /app/clinical-service.jar &

# 3. Start Hospitalization Service (Connects to Hospitalization DB)
echo "Starting Hospitalization Service..."
java -Dspring.data.mongodb.uri=mongodb://admin:admin@mongodb:27017/hospitalization_db?authSource=admin -jar /app/hospitalization-service.jar &

# Keep the container alive by waiting for all background processes
wait