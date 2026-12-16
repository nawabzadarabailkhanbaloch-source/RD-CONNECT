# RD Social — Project Documentation & Google Play Store (.aab) Guide

## 1. App Identity & Build Configuration
- **App Name:** RD Social (`app/src/main/res/values/strings.xml`)
- **Application ID (Package Name):** `com.aistudio.rdsocial.xqmzpk` (`app/build.gradle.kts`)
- **Version:** `versionCode = 1`, `versionName = "1.0"`
- **SDK Targets:** `minSdk = 24`, `compileSdk = 36`, `targetSdk = 36`
- **Play Store 512×512 Icon:** `app/src/main/ic_launcher-playstore.png`
- **Adaptive & Density Icons:** `app/src/main/res/mipmap-anydpi-v26/` and `app/src/main/res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/`

## 2. Project File Structure
### Core App & State
- `app/src/main/java/com/example/MainActivity.kt` — Edge-to-edge scaffold, adaptive `NavigationBar` / `NavigationRail`, modals & navigation host
- `app/src/main/java/com/example/model/SocialModels.kt` — Data models for UserProfile, Stories, Posts, Comments/Replies, Reels, Groups, Messages, Notifications
- `app/src/main/java/com/example/data/SocialSeedData.kt` — Out-of-the-box sample dataset
- `app/src/main/java/com/example/viewmodel/SocialViewModel.kt` — Reactive state management (`StateFlow`), Phone + OTP auth (`123456` demo code), Delete Account, and CRUD actions

### Screens & Components
- `app/src/main/java/com/example/ui/screens/HomeFeedScreen.kt` — Stories bar, Photo/Video post composer, For You / Following feed
- `app/src/main/java/com/example/ui/screens/ReelsScreen.kt` — Full-screen vertical `VerticalPager` reels with autoplay, mute, audio ticker, likes, comments & save
- `app/src/main/java/com/example/ui/screens/ExploreScreen.kt` — Search, trending hashtags, viral grid, and joinable Community Groups + group composer
- `app/src/main/java/com/example/ui/screens/MessagesScreen.kt` — Responsive Direct Messages inbox & chat thread with emoji bar and image attachments
- `app/src/main/java/com/example/ui/screens/ProfileScreen.kt` — Cover photo, avatar, stats, Posts/Reels/Saved tabs, Edit Profile, and Phone-only Login/Sign Up + 6-digit OTP verification
- `app/src/main/java/com/example/ui/components/SocialComponents.kt` — Top bar, theme toggle, avatars, and `PostCard`
- `app/src/main/java/com/example/ui/components/StoryOverlay.kt` — Interactive full-screen 24h Story viewer & Add Story modal
- `app/src/main/java/com/example/ui/components/CommentsSheet.kt` — Comments & nested replies modal sheet
- `app/src/main/java/com/example/ui/components/NotificationsSheet.kt` — Notifications filter & read-state modal
- `app/src/main/java/com/example/ui/components/LegalAndSettingsDialogs.kt` — Profile Settings sheet, Privacy Policy modal, Terms of Service modal, and Delete Account confirmation

### Theme, Fonts & Visual Assets
- `app/src/main/java/com/example/ui/theme/Color.kt`, `Type.kt`, `Theme.kt` — Light/Dark Material 3 color schemes and typography (`Space Grotesk` + `Plus Jakarta Sans`)
- `app/src/main/res/font/space_grotesk.ttf`, `plus_jakarta_sans.ttf`
- `app/src/main/res/drawable/` — Bundled visual assets (`img_cover_cityscape.jpg`, `img_post_coffee_studio.jpg`, `img_post_neon_street.jpg`, `img_reel_skate_sunset.jpg`, `img_rd_social_icon.jpg`)

---

## 3. How to Export & Build the Android App Bundle (.aab)

### Option A: Directly Inside Google AI Studio
1. Open the **Settings / Export** menu in the top-right toolbar of AI Studio.
2. Choose **Generate APK / AAB** to build a signed Android App Bundle directly in the cloud, **or** select **Download ZIP** / **Push to GitHub** to download the complete source code locally.

### Option B: Build Locally in Android Studio / Terminal
1. Download the project ZIP (or clone from GitHub) and open the root folder in **Android Studio**.
2. Wait for Gradle sync to finish.
3. Generate a release upload keystore (if you do not already have one):
   ```bash
   keytool -genkey -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
   ```
4. Set signing environment variables and build the signed release `.aab`:
   ```bash
   export KEYSTORE_PATH="$(pwd)/my-upload-key.jks"
   export STORE_PASSWORD="YOUR_KEYSTORE_PASSWORD"
   export KEY_PASSWORD="YOUR_KEY_PASSWORD"
   ./gradlew :app:bundleRelease
   ```
   The output bundle will be generated at:
   `app/build/outputs/bundle/release/app-release.aab`

*(Alternatively, in Android Studio go to **Build -> Generate Signed Bundle / APK -> Android App Bundle**.)*

---

## 4. Uploading to Google Play Store (Play Console)

1. **Create App:** Sign in to [Google Play Console](https://play.google.com/console), click **Create app**, set **App name** to `RD Social`, choose **App**, and select **Free** (or Paid).
2. **Store Listing Assets:**
   - Upload `app/src/main/ic_launcher-playstore.png` as your **512×512 App icon**.
   - Add a **1024×500 Feature graphic** and mobile/tablet screenshots from the emulator.
3. **App Content & Data Safety (Required):**
   - **Privacy Policy URL:** Host your Privacy Policy webpage (matching the in-app Privacy Policy text) and paste the public URL in **App content -> Privacy policy**.
   - **Account Deletion:** In **Data safety**, declare that users can delete their account directly inside the app via **Profile -> Settings -> Delete Account** (and provide a web deletion info URL if requested).
   - **Permissions:** RD Social uses the zero-permission Android Photo Picker (`PickVisualMedia`) and requests no broad storage permissions.
   - **App Access (Reviewers):** Provide test instructions for Google Play reviewers:
     - Open **Profile -> Switch / Sign In**, enter any mobile number (e.g. `+92 3001234567`), tap **Send OTP**, and enter the demo verification code **`123456`**.
4. **Upload `.aab` & Roll Out:**
   - Go to **Testing -> Internal testing** (recommended first) or **Production -> Create new release**.
   - Let Google Play manage **Play App Signing**, upload `app-release.aab`, add release notes, click **Next -> Save -> Send for review**.
