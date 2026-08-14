# Implementation Plan - Fix Firestore Data Fetching

The user is unable to fetch notes from Firestore. Initial investigation revealed that the data fetching logic in `NoteScreen.kt` has inverted error handling and improper state management for Compose.

## User Review Required

> [!IMPORTANT]
> The current code attempts to fetch data from a collection named **"alphaNotes"**. Please ensure that your Firestore collection is exactly named **"alphaNotes"** (case-sensitive) and that the documents follow the `AlphaNote` model structure (fields: `id`, `title`, `description`).

## Proposed Changes

### UI Layer

#### [MODIFY] [NoteScreen.kt](file:///C:/Users/rajat/AndroidStudioProjects/AlphaNotes/app/src/main/java/com/example/alphanotes/screens/NoteScreen.kt)
- Change `notesList` from `mutableListOf` to `mutableStateListOf` to ensure recomposition when the list is updated.
- Fix the `addSnapshotListener` logic:
    - Change `if (error != null)` to `if (error == null)`.
    - Update the list only when data is successfully retrieved.
    - Set the loading state (`dataValue`) correctly.
- Add basic error logging to help debug if something else fails (e.g., permission issues).

## Verification Plan

### Automated Tests
- I will perform a build to ensure no syntax errors were introduced.

### Manual Verification
1. Deploy the app to the device.
2. Check if the notes from the "alphaNotes" collection appear on the screen.
3. Verify that the loading indicator disappears once data is fetched.
