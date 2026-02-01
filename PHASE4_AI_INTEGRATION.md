# Phase 4: AI Integration ✅

## What Was Completed

### 1. OpenAI API Integration
- **API Models**: Created complete request/response models for OpenAI Chat API
  - `ChatRequest`: Model, messages, temperature, max_tokens
  - `ChatResponse`: Response with choices, usage, error handling
  - `Message`: Role and content for conversation
  - `Error`: Error response handling
  
- **OpenAIService**: Retrofit interface for API calls
  - `chatCompletion()`: Main method to send chat requests
  
- **RetrofitClient**: Singleton client with:
  - API key handling
  - Request/response logging (for debugging)
  - Timeout configuration (30 seconds)
  - Error handling

### 2. ChatViewModel Updates
- **Real AI Integration**: Replaced mock responses with actual OpenAI API calls
- **Conversation History**: Builds full conversation context from previous messages
- **System Prompt**: Added health assistant context to guide AI responses
- **Error Handling**:
  - Network errors
  - API errors
  - Empty responses
  - Fallback to mock responses when API unavailable
- **Loading States**: Proper loading indicators during API calls

### 3. Configuration
- **Config.java**: Updated with OpenAI API key placeholder
- **Base URL**: Configured for OpenAI API endpoint
- **Model Selection**: Using GPT-3.5-turbo (can be changed to GPT-4)
- **Parameters**:
  - Temperature: 0.7 (balanced creativity)
  - Max Tokens: 500 (response length limit)

### 4. Dependencies Added
- OkHttp: HTTP client for Retrofit
- OkHttp Logging Interceptor: For debugging API calls

## Files Created

### Network Layer
- `network/ApiModels.java` - Request/Response models
- `network/OpenAIService.java` - Retrofit service interface
- `network/RetrofitClient.java` - API client setup

### Updated Files
- `viewmodel/ChatViewModel.java` - Now uses real AI API
- `Config.java` - API key configuration
- `gradle/libs.versions.toml` - Added OkHttp dependencies
- `app/build.gradle.kts` - Added OkHttp dependencies

## How to Set Up OpenAI API Key

### Step 1: Get Your API Key
1. Go to https://platform.openai.com/
2. Sign up or log in
3. Navigate to API Keys section
4. Create a new secret key
5. Copy the key (you won't see it again!)

### Step 2: Add API Key to Config.java
1. Open `app/src/main/java/com/rk202899/aivirtualdoctor/Config.java`
2. Find the line: `public static final String OPENAI_API_KEY = "YOUR_OPENAI_API_KEY_HERE";`
3. Replace `YOUR_OPENAI_API_KEY_HERE` with your actual API key:
   ```java
   public static final String OPENAI_API_KEY = "sk-your-actual-api-key-here";
   ```

### Step 3: Test
1. Sync Gradle files
2. Build and run the app
3. Send a message in chat
4. You should receive a real AI response!

## How to Test Phase 4

1. **Without API Key (Demo Mode)**
   - Leave API key as placeholder
   - App will use mock responses
   - Error message will show "API key not configured"

2. **With API Key (Real AI)**
   - Add your OpenAI API key to Config.java
   - Sync and rebuild
   - Send messages and get real AI responses
   - Check Logcat for API call logs

3. **Test Different Scenarios**
   - Ask health questions
   - Check conversation context (AI remembers previous messages)
   - Test network errors (turn off internet)
   - Test with invalid API key

## API Configuration

### Current Settings
- **Model**: `gpt-3.5-turbo` (cost-effective, fast)
- **Temperature**: `0.7` (balanced - not too creative, not too robotic)
- **Max Tokens**: `500` (limits response length)

### To Use GPT-4 (Better Quality, More Expensive)
In `ChatViewModel.java`, change:
```java
private static final String AI_MODEL = "gpt-4";
```

### To Adjust Response Length
Change `MAX_TOKENS`:
- 250: Short responses
- 500: Medium responses (current)
- 1000: Long, detailed responses

### To Adjust Creativity
Change `TEMPERATURE`:
- 0.0: Very focused, deterministic
- 0.7: Balanced (current)
- 1.0+: More creative, varied responses

## Error Handling

The app handles various error scenarios:

1. **API Key Not Configured**
   - Falls back to mock responses
   - Shows error message to user

2. **Network Errors**
   - Shows error message
   - Falls back to mock response
   - User can retry

3. **API Errors** (Invalid key, rate limits, etc.)
   - Shows specific error message
   - Falls back to mock response

4. **Empty Responses**
   - Handles gracefully
   - Shows error message

## Cost Considerations

### GPT-3.5-turbo Pricing (as of 2024)
- Input: ~$0.50 per 1M tokens
- Output: ~$1.50 per 1M tokens
- Average conversation: ~500-1000 tokens
- Cost per conversation: ~$0.001-0.002

### Tips to Reduce Costs
1. Use GPT-3.5-turbo instead of GPT-4
2. Limit max_tokens (currently 500)
3. Implement rate limiting
4. Cache common responses
5. Monitor usage in OpenAI dashboard

## Security Best Practices

⚠️ **IMPORTANT**: Never commit API keys to Git!

1. **Current Setup**: API key is in Config.java (not ideal for production)
2. **Better Approach**: Use environment variables or BuildConfig
3. **Production**: Use secure storage or backend proxy

### Recommended: Use BuildConfig
1. Add to `local.properties`:
   ```
   OPENAI_API_KEY=sk-your-key-here
   ```
2. Add to `build.gradle.kts`:
   ```kotlin
   defaultConfig {
       buildConfigField("String", "OPENAI_API_KEY", "\"${project.findProperty("OPENAI_API_KEY") ?: ""}\"")
   }
   ```
3. Use in code:
   ```java
   BuildConfig.OPENAI_API_KEY
   ```

## Next Steps

Once Phase 4 is confirmed working, we'll move to **Phase 5: Additional Features** where we'll build:
- Symptom checker screen
- Health tips/articles screen
- Profile/Settings screen

## Troubleshooting

### Build Errors
- **OkHttp not found**: Sync Gradle files
- **Retrofit errors**: Check dependencies are added

### Runtime Errors
- **"API key not configured"**: Add your API key to Config.java
- **Network errors**: Check internet connection
- **401 Unauthorized**: Invalid API key
- **429 Too Many Requests**: Rate limit exceeded (wait or upgrade plan)

### API Issues
- **Slow responses**: Normal for AI API (1-5 seconds)
- **Timeout errors**: Increase timeout in RetrofitClient
- **Empty responses**: Check API response in Logcat

---

**Status**: ✅ Phase 4 Complete
**Ready for**: Phase 5 - Additional Features

## Notes

- The app gracefully falls back to mock responses if API is unavailable
- All API calls are logged for debugging (check Logcat)
- Conversation history is maintained for context-aware responses
- System prompt guides AI to be a helpful health assistant
