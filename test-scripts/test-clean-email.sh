#!/bin/bash

# Test clean email submission
echo "Testing clean email submission..."

RESPONSE=$(curl -s -X POST http://localhost:8080/api/emails \
  -H "Content-Type: application/json" \
  -d '{
    "sender": "colleague@company.com",
    "recipient": "admin@company.com",
    "subject": "Monthly Report",
    "body": "Please find the attached monthly report for your review. All metrics are looking positive this month.",
    "attachments": ["report.pdf", "charts.xlsx"]
  }')

echo "Response:"
echo $RESPONSE | jq '.' 2>/dev/null || echo $RESPONSE

echo -e "\n✅ Clean email test completed"