# OAuth2 Setup Guide for AI Assistant

This guide will help you set up OAuth2 authentication with Google and GitHub for your AI Assistant application.

## Prerequisites

1. **Google OAuth2 Setup**
   - Go to [Google Cloud Console](https://console.cloud.google.com/)
   - Create a new project or select existing one
   - Enable Google+ API
   - Go to "Credentials" → "Create Credentials" → "OAuth 2.0 Client IDs"
   - Set Application Type to "Web application"
   - Add Authorized redirect URIs:
     - `http://localhost:8080/login/oauth2/code/google` (for development)
     - `https://yourdomain.com/login/oauth2/code/google` (for production)
   - Copy Client ID and Client Secret

2. **GitHub OAuth2 Setup**
   - Go to [GitHub Developer Settings](https://github.com/settings/developers)
   - Click "New OAuth App"
   - Fill in the form:
     - Application name: "AI Assistant"
     - Homepage URL: `http://localhost:8080` (for development)
     - Authorization callback URL: `http://localhost:8080/login/oauth2/code/github`
   - Copy Client ID and Client Secret

## Environment Variables

Create a `.env` file in your project root (or set these in your system environment):

```bash
# OAuth2 Credentials
GOOGLE_CLIENT_ID=your_google_client_id_here
GOOGLE_CLIENT_SECRET=your_google_client_secret_here
GITHUB_CLIENT_ID=your_github_client_id_here
GITHUB_CLIENT_SECRET=your_github_client_secret_here

# JWT Configuration
JWT_SECRET=your_jwt_secret_here

# Database
OPENROUTER_API_KEY=your_openrouter_api_key_here
```

## Testing OAuth2

1. **Start your application**
   ```bash
   mvn spring-boot:run
   ```

2. **Access the test page**
   - Open `http://localhost:8080/oauth-test.html`
   - This page will show available OAuth2 providers and test the login flow

3. **Test OAuth2 Login**
   - Click "Login with Google" or "Login with GitHub"
   - Complete the OAuth2 flow
   - You should be redirected back with a JWT token

## OAuth2 Flow

1. User clicks OAuth2 login button
2. User is redirected to provider (Google/GitHub)
3. User authorizes your application
4. Provider redirects back to `/login/oauth2/code/{provider}`
5. Spring Security processes the OAuth2 response
6. `OAuth2AuthenticationSuccessHandler` creates/updates user and generates JWT
7. User is redirected to frontend with JWT token

## API Endpoints

- `GET /api/v1/oauth2/providers` - Check available OAuth2 providers
- `GET /api/v1/oauth2/login-urls` - Get OAuth2 login URLs
- `GET /oauth2/authorization/google` - Start Google OAuth2 flow
- `GET /oauth2/authorization/github` - Start GitHub OAuth2 flow

## Troubleshooting

### Common Issues

1. **"Invalid redirect URI" error**
   - Ensure redirect URIs in Google/GitHub console match exactly
   - Check for trailing slashes or protocol mismatches

2. **"Client not found" error**
   - Verify environment variables are set correctly
   - Restart application after setting environment variables

3. **CORS issues**
   - Check CORS configuration in `SecurityConfig.java`
   - Ensure frontend URL is allowed

4. **Database connection issues**
   - Verify PostgreSQL is running
   - Check database credentials in `application.yml`

### Debug Mode

Add this to `application.yml` for detailed OAuth2 logging:

```yaml
logging:
  level:
    org.springframework.security: DEBUG
    org.springframework.security.oauth2: DEBUG
```

## Security Considerations

1. **Never commit OAuth2 secrets to version control**
2. **Use environment variables for sensitive data**
3. **Implement proper JWT token validation**
4. **Consider adding CSRF protection for production**
5. **Use HTTPS in production**

## Next Steps

After OAuth2 is working:
1. Implement project/file system services
2. Add AI chat integration
3. Build the frontend application
4. Add proper error handling and user feedback

