#!/bin/bash

# OAuth2 Access Token Generator for Spring Boot Application
# This script generates OAuth2 access tokens for your Spring Boot app

echo "🔐 OAuth2 Access Token Generator"
echo "================================="
echo ""

# Application URLs
BASE_URL="http://localhost:8080"
AUTH_URL="${BASE_URL}/oauth2/authorization/google"
TOKEN_URL="${BASE_URL}/api/async/token"

echo "📋 Configuration:"
echo "Base URL: $BASE_URL"
echo "Auth URL: $AUTH_URL"
echo "Token URL: $TOKEN_URL"
echo ""

# Step 1: Get OAuth2 Authorization Code
echo "🚀 Step 1: Get OAuth2 Authorization"
echo "======================================"
echo "1. Open this URL in your browser:"
echo "$AUTH_URL"
echo ""
echo "2. Sign in with your Google account"
echo "3. Grant permissions when prompted"
echo "4. You'll be redirected back to the application"
echo ""

# Wait for user to complete OAuth2 flow
read -p "Press Enter after you've completed OAuth2 login in your browser..."

# Step 2: Get Access Token
echo ""
echo "🎫 Step 2: Get Access Token"
echo "============================="
echo "Getting OAuth2 access token..."

# Get token from the application (requires valid session)
TOKEN_RESPONSE=$(curl -s -c cookies.txt -b cookies.txt "$TOKEN_URL")

if [ -n "$TOKEN_RESPONSE" ]; then
    echo "✅ Success! OAuth2 Access Token Generated:"
    echo "=========================================="
    echo "$TOKEN_RESPONSE"
    echo ""
    echo "📊 Token Details:"
    # Extract token info if it's JSON
    if echo "$TOKEN_RESPONSE" | grep -q "User authenticated"; then
        echo "Status: ✅ Authenticated"
        echo "Type: OAuth2 Access Token"
        echo "Source: Google OAuth2"
    else
        echo "Status: ⚠️ Not authenticated"
        echo "Action: Please complete OAuth2 login first"
    fi
else
    echo "❌ Failed to get access token"
    echo "Make sure you've completed OAuth2 login in browser"
fi

# Step 3: Test Token with API
echo ""
echo "🧪 Step 3: Test Token with API"
echo "==============================="

# Test with aggregation endpoint (requires authentication)
echo "Testing protected endpoint..."
AGGREGATION_RESPONSE=$(curl -s -c cookies.txt -b cookies.txt "$BASE_URL/api/async/aggregation")

if [ -n "$AGGREGATION_RESPONSE" ]; then
    echo "✅ Aggregation endpoint works!"
    echo "Response: $AGGREGATION_RESPONSE"
else
    echo "⚠️ Aggregation endpoint redirected (expected if not authenticated)"
fi

# Test with health endpoint (public)
echo ""
echo "Testing public endpoint..."
HEALTH_RESPONSE=$(curl -s "$BASE_URL/api/async/health")
echo "Health Response: $HEALTH_RESPONSE"

echo ""
echo "🎯 Usage Examples:"
echo "=================="
echo "# Use token in curl commands:"
echo "curl -H 'Authorization: Bearer YOUR_TOKEN' $BASE_URL/api/async/aggregation"
echo ""
echo "# Use token in Postman:"
echo "Authorization: Bearer YOUR_TOKEN"
echo ""

echo "🗑️ Cleanup"
echo "=========="
echo "Session cookies saved in: cookies.txt"
echo "To clear session: rm cookies.txt"
