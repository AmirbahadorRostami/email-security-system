#!/bin/bash

# Test incident management functionality
echo "Testing incident management..."

# Create a high-severity incident
echo -e "\n📝 Creating high-severity incident..."
INCIDENT_RESPONSE=$(curl -s -X POST http://localhost:8082/api/incidents \
  -H "Content-Type: application/json" \
  -d '{
    "emailId": "123e4567-e89b-12d3-a456-426614174000",
    "threatType": "phishing",
    "severity": "HIGH"
  }')

echo "Incident created:"
echo $INCIDENT_RESPONSE | jq '.' 2>/dev/null || echo $INCIDENT_RESPONSE

# Get incident by status
echo -e "\n🔍 Getting incidents by status (OPEN)..."
STATUS_RESPONSE=$(curl -s http://localhost:8082/api/incidents/status/OPEN)
echo $STATUS_RESPONSE | jq '.' 2>/dev/null || echo $STATUS_RESPONSE

# Get incidents by severity
echo -e "\n⚡ Getting incidents by severity (HIGH)..."  
SEVERITY_RESPONSE=$(curl -s http://localhost:8082/api/incidents/severity/HIGH)
echo $SEVERITY_RESPONSE | jq '.' 2>/dev/null || echo $SEVERITY_RESPONSE

# Create a critical incident
echo -e "\n🚨 Creating critical-severity incident..."
CRITICAL_RESPONSE=$(curl -s -X POST http://localhost:8082/api/incidents \
  -H "Content-Type: application/json" \
  -d '{
    "emailId": "456e7890-e89b-12d3-a456-426614174001", 
    "threatType": "malware",
    "severity": "CRITICAL"
  }')

echo "Critical incident created:"
echo $CRITICAL_RESPONSE | jq '.' 2>/dev/null || echo $CRITICAL_RESPONSE

echo -e "\n✅ Incident management test completed"