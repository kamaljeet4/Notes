# Implementation Plan - Google Sign-In with Firebase

This plan covers adding Google Sign-In to AlphaNotes using the modern **Credential Manager API**.

## User Review Required

> [!IMPORTANT]
> To make Google Sign-In work, you MUST add your **SHA-1 fingerprint** to your Firebase project.

### How to get your SHA-1 fingerprint:
1.  In Android Studio, click the **Gradle** tab on the right side.
2.  Navigate to **AlphaNotes > Tasks > android > signingReport**.
3.  Double-click `signingReport`.
4.  Copy the **SHA1** code from the **Run** window at the bottom.
5.  Go to the [Firebase Console](https://console.firebase.google.com/), open **Project Settings** (gear icon), and under **Your apps**, click **Add fingerprint** and paste the SHA1.

## Proposed Changes

### Configuration

#### [MODIFY] [libs.versions.toml](file:///C:/Users/rajat/AndroidStudioProjects/AlphaNotes/gradle/libs.versions.toml)
- Add versions and libraries for:
    - `com.google.firebase:firebase-auth`
    - `androidx.credentials:credentials`
    - `androidx.credentials:credentials-play-services-auth`
    - `com.google.android.libraries.identity.googleid:googleid`

#### [MODIFY] [build.gradle.kts](file:///C:/Users/rajat/AndroidStudioProjects/AlphaNotes/app/build.gradle.kts)
- Add the new dependencies to the `dependencies` block.

### Logic & UI

#### [NEW] [GoogleSignInUtils.kt](file:///C:/Users/rajat/AndroidStudioProjects/AlphaNotes/app/src/main/java/com/example/alphanotes/utils/GoogleSignInUtils.kt)
- Create a helper class to handle the Credential Manager request for Google Sign-In.

#### [NEW] [LoginScreen.kt](file:///C:/Users/rajat/AndroidStudioProjects/AlphaNotes/app/src/main/java/com/example/alphanotes/screens/LoginScreen.kt)
- Build a simple, clean login screen with a "Sign in with Google" button.

#### [MODIFY] [NavScreensRoute.kt](file:///C:/Users/rajat/AndroidStudioProjects/AlphaNotes/app/src/main/java/com/example/alphanotes/navigation/NavScreensRoute.kt)
- Add the `LoginScreen` route.

#### [MODIFY] [NoteNavigation.kt](file:///C:/Users/rajat/AndroidStudioProjects/AlphaNotes/app/src/main/java/com/example/alphanotes/navigation/NoteNavigation.kt)
- Add `LoginScreen` to the `NavHost`.

#### [MODIFY] [SplashScreen.kt](file:///C:/Users/rajat/AndroidStudioProjects/AlphaNotes/app/src/main/java/com/example/alphanotes/screens/SplashScreen.kt)
- Update to check `FirebaseAuth.getInstance().currentUser`. If authenticated, go to `NoteScreen`; otherwise, go to `LoginScreen`.

### Data Isolation

#### [MODIFY] [AlphaNote.kt](file:///C:/Users/rajat/AndroidStudioProjects/AlphaNotes/app/src/main/java/com/example/alphanotes/models/AlphaNote.kt)
- Add `userId: String = ""` to the data class.

#### [MODIFY] [NoteScreen.kt](file:///C:/Users/rajat/AndroidStudioProjects/AlphaNotes/app/src/main/java/com/example/alphanotes/screens/NoteScreen.kt)
- Filter notes by the current user's ID.

#### [MODIFY] [InsertData.kt](file:///C:/Users/rajat/AndroidStudioProjects/AlphaNotes/app/src/main/java/com/example/alphanotes/screens/InsertData.kt)
- Save the current user's ID with every new note.

## Verification Plan

### Manual Verification
- **First Run**: Ensure the app shows the Login screen.
- **Sign In**: Tap the Google button, select an account, and verify it navigates to the notes list.
- **Persistence**: Restart the app; it should skip the Login screen and go straight to notes.
- **Privacy**: Verify that if a user logs in with a different account, they don't see notes from other users.
