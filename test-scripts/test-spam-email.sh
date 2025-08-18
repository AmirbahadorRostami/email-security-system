#!/bin/bash

# Test spam email submission
echo "Testing spam email submission..."

RESPONSE=$(curl -s -X POST http://localhost:8080/api/emails \
  -H "Content-Type: application/json" \
  -d '{
    "sender": "noreply@amazing-deals.com",
    "recipient": "customer@company.com",
    "subject": "FREE MONEY!!! LIMITED TIME OFFER!!!",
    "body": "CONGRATULATIONS!!! You have won $1,000,000 in our exclusive lottery! Click here now to claim your prize before the offer expires! No purchase necessary! Act fast!",
    "attachments": []
  }')

echo "Response:"
echo $RESPONSE | jq '.' 2>/dev/null || echo $RESPONSE

echo -e "\n📧 Spam email test completed (should detect medium threat)"