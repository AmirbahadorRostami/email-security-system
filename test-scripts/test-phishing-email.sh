#!/bin/bash

# Test phishing email submission
echo "Testing phishing email submission..."

RESPONSE=$(curl -s -X POST http://localhost:8080/api/emails \
  -H "Content-Type: application/json" \
  -d '{
    "sender": "security@fake-bank.com",
    "recipient": "victim@company.com",
    "subject": "URGENT: Verify your account immediately or face suspension!",
    "body": "Your bank account has been flagged for suspicious activity. Click here to verify your credentials immediately or your account will be suspended within 24 hours: http://phishing-site.com/verify-now",
    "attachments": []
  }')

echo "Response:"
echo $RESPONSE | jq '.' 2>/dev/null || echo $RESPONSE

echo -e "\n🚨 Phishing email test completed (should detect high threat)"