# OAuth2 Access Token Commands

## 🚀 Quick OAuth2 Token Generation

### **Method 1: Browser Flow (Recommended)**

#### **Step 1: Start Application**
```bash
mvn spring-boot:run
```

#### **Step 2: OAuth2 Login**
```bash
# Open in browser
open http://localhost:8080/oauth2/authorization/google
```

#### **Step 3: Get Token**
```bash
# After successful login, get token
curl -c cookies.txt -b cookies.txt http://localhost:8080/api/async/token
```

### **Method 2: Automated Script**

```bash
# Run the OAuth2 token generator
./get-oauth2-access-token.sh
```

### **Method 3: Manual Token Extraction**

#### **Step 1: Complete OAuth2 Flow**
1. Visit: `http://localhost:8080/api/async/aggregation`
2. Redirect to Google OAuth2
3. Login with Google account
4. Grant permissions
5. Redirect back to application

#### **Step 2: Extract Session**
```bash
# Get session cookies from browser
# Use cookies to access token endpoint
curl -b "JSESSIONID=your-session-id" http://localhost:8080/api/async/token
```

## 🎫 Token Usage Examples

### **With Token in Headers**
```bash
# Once you have the token, use it like this:
TOKEN="your-oauth2-token-here"

curl -H "Authorization: Bearer $TOKEN" \
     -H "Content-Type: application/json" \
     http://localhost:8080/api/async/aggregation

curl -H "Authorization: Bearer $TOKEN" \
     -H "Content-Type: application/json" \
     http://localhost:8080/api/async/basic

curl -H "Authorization: Bearer $TOKEN" \
     -H "Content-Type: application/json" \
     http://localhost:8080/api/async/annotation
```

### **With Session Cookies**
```bash
# Use session cookies directly
curl -b "JSESSIONID=your-session-id" \
     -H "Content-Type: application/json" \
     http://localhost:8080/api/async/aggregation
```

## 🔍 Testing Commands

### **Test Public Endpoint**
```bash
# Should work without authentication
curl http://localhost:8080/api/async/health
```

### **Test Protected Endpoint**
```bash
# Should redirect to OAuth2
curl -v http://localhost:8080/api/async/aggregation
# Expected: 302 Redirect to Google OAuth2
```

### **Test Token Endpoint**
```bash
# Check authentication status
curl http://localhost:8080/api/async/token
# Expected: "No authenticated user" or user info
```

## 🎯 Complete Workflow

### **1. Start Application**
```bash
mvn spring-boot:run
```

### **2. Complete OAuth2 Login**
```bash
# Browser automation (optional)
open http://localhost:8080/oauth2/authorization/google
```

### **3. Generate Token**
```bash
# Use the script
./get-oauth2-access-token.sh
```

### **4. Use Token**
```bash
# Test with protected endpoints
curl -H "Authorization: Bearer YOUR_TOKEN" \
     http://localhost:8080/api/async/aggregation
```

## 📊 Expected Responses

### **Successful Token**
```
User authenticated: user-email@gmail.com (user-email@gmail.com)
```

### **No Authentication**
```
No OAuth2 client found. Are you logged in with Google?
```

### **Protected Endpoint Response**
```
Combined Response:<br>
<b>Headers API: 217.136.134.31 (https://httpbin.org/get)</b><br>
<b>Users API: USER_SERVICE_UNAVAILABLE</b><br>
<b>Currency API: USD -> 166 rates</b><br>
```

## 🔧 Troubleshooting

### **Issue: "No OAuth2 client found"**
- **Solution**: Complete OAuth2 login first
- **Command**: Visit `http://localhost:8080/oauth2/authorization/google`

### **Issue: "Redirect loop"**
- **Solution**: Clear browser cookies
- **Command**: Delete session cookies

### **Issue: "Invalid token"**
- **Solution**: Generate fresh token
- **Command**: Re-run OAuth2 flow

## 🎉 Success Criteria

✅ **OAuth2 login completes**  
✅ **Token endpoint returns user info**  
✅ **Protected endpoints accessible with token**  
✅ **No redirect loops**  
✅ **Session management working**  

Your OAuth2 implementation is ready! 🚀
