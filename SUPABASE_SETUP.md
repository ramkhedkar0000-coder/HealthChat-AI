# Supabase Setup Guide

## Step 1: Create Supabase Project

1. Go to https://supabase.com
2. Sign up or log in
3. Click "New Project"
4. Fill in:
   - **Name**: HealthChat AI (or your choice)
   - **Database Password**: Create a strong password (save it!)
   - **Region**: Choose closest to your users
5. Click "Create new project"
6. Wait for project to be created (2-3 minutes)

## Step 2: Get Your API Keys

1. In your Supabase project dashboard, go to **Settings** → **API**
2. Copy these values:
   - **Project URL** (e.g., `https://xxxxx.supabase.co`)
   - **anon/public key** (starts with `eyJ...`)

## Step 3: Add Keys to Config.java

1. Open `app/src/main/java/com/rk202899/aivirtualdoctor/Config.java`
2. Replace the placeholders:

```java
public static final String SUPABASE_URL = "https://your-project.supabase.co";
public static final String SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...";
```

## Step 4: Create Database Tables

1. In Supabase dashboard, go to **SQL Editor**
2. Click "New query"
3. Copy and paste the SQL from `supabase_schema.sql` (see below)
4. Click "Run" to execute

## Step 5: Enable Row Level Security (RLS)

The SQL schema includes RLS policies, but verify:

1. Go to **Authentication** → **Policies**
2. Ensure RLS is enabled for the `messages` table
3. Verify policies are created (see SQL schema)

## Step 6: Test Authentication

1. Build and run your app
2. Try signing up with a new email
3. Check Supabase dashboard → **Authentication** → **Users** to see the new user
4. Try logging in with the same credentials

## Step 7: Test Chat Sync

1. After logging in, send some messages in chat
2. Go to Supabase dashboard → **Table Editor** → **messages**
3. You should see your messages synced to the cloud

---

## Troubleshooting

### "Supabase not configured" error
- Check that you've added your keys to Config.java
- Ensure keys are correct (no extra spaces)
- Rebuild the app after adding keys

### Authentication fails
- Check email format is valid
- Password must be at least 6 characters
- Check Supabase dashboard for error logs

### Messages not syncing
- Verify RLS policies are set up correctly
- Check that user is authenticated (has access token)
- Check Supabase logs for errors

### Network errors
- Check internet connection
- Verify Supabase URL is correct
- Check if Supabase project is active

---

## Security Notes

⚠️ **Important**: 
- The `anon` key is safe to use in client apps (it's public)
- RLS (Row Level Security) ensures users can only access their own data
- Never commit your `service_role` key to git (it has admin access)

---

## Next Steps

Once Supabase is set up:
- ✅ Real user authentication
- ✅ Cloud sync for chat history
- ✅ User profiles in database
- ✅ Secure data storage with RLS

Your app is now production-ready with a real backend! 🚀
