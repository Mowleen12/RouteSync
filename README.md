<div align="center">
<img width="1200" height="475" alt="GHBanner" src="https://ai.google.dev/static/site-assets/images/share-ais-513315318.png" />
</div>

# Run and deploy your AI Studio app

This contains everything you need to run your app locally.

View your app in AI Studio: https://ai.studio/apps/afcf1226-251b-44fa-8699-2eb4e5039dd2

## Run Locally

**Prerequisites:**  [Android Studio](https://developer.android.com/studio)


1. Open Android Studio
2. Select **Open** and choose the directory containing this project
3. Allow Android Studio to fix any incompatibilities as it imports the project.
4. Create a file named `.env` in the project directory from `.env.example`.
5. Set `ROUTESYNC_API_BASE_URL` to the deployed RouteSync Web origin (for example, `https://your-app.vercel.app`). The app uses that API for sign-in, workspace refresh, passenger attendance, and driver boarding updates.
6. Configure `GEMINI_API_KEY` only if you enable Gemini API calls.
7. Remove this line from the app's `build.gradle.kts` file: `signingConfig = signingConfigs.getByName("debugConfig")`
8. Run the app on an emulator or physical device.
9. If you have already published your app in AI Studio, please [request upload key reset](https://support.google.com/googleplay/android-developer/answer/9842756#zippy=%2Crequest-an-upload-key-reset) in Google Play Console.

The Android app must use the public API origin only. Never add Supabase secret keys to this project. Password-based sign-in uses the same Supabase Auth-backed accounts as the web console.
