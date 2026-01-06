# Bookify - Software Engineering Project

Welcome to the Bookify repository. This project is a Monorepo containing both the Android Application and the Node.js Backend.

## CRITICAL: How to Open the Project Correctly

**Do NOT open the root folder (`proiect-inginerie-software-bookify`) directly in Android Studio.** If you do this, the Android modules will not be detected, and Run configurations will be missing.

### Correct Way to Open in Android Studio:
1.  Launch **Android Studio**.
2.  Click **Open**.
3.  Navigate inside the cloned repository folder.
4.  Select the **`BookifyApp`** subfolder.
5.  Click **OK**.

*Android Studio will now automatically sync Gradle and generate the necessary configuration files for your machine.*

---

## Cloud Architecture & "Plug & Play" Setup

This project has been migrated to a fully cloud-based architecture. **You do NOT need to run the Node.js server locally anymore.**

### Technology Stack
* **Android App:** Kotlin, Jetpack Compose (MVVM Architecture).
* **Backend API:** Node.js + Express (Hosted on **Render Cloud**).
* **Database:** Microsoft Azure SQL Database.
* **Authentication:** Firebase Authentication (Google).

### How to Run the App
Since the backend is hosted in the cloud:
1.  Open the project in Android Studio (as described above).
2.  Select your emulator or physical device.
3.  Press **Run (▶)**.

The app will automatically connect to the live server (`https://...onrender.com`).
*Note: Since the backend is hosted on the Render Free Tier, the first request after a period of inactivity might take ~50 seconds (Cold Start). Please be patient. BEFORE ENTERING THE APP, TO WAKE UP THE SERVER FASTER, OPEN THIS LINK IN YOUR BROWSER FIRST:
HTTPS://SERVERBOOKIFY.ONRENDER.COM/*  

### Important Notes for Developers
* **No Local Server:** You do not need to run `npm start` or install `node_modules` locally unless you are specifically developing/debugging backend features.
* **No `serviceAccountKey.json`:** The local Firebase key file is no longer required. The backend handles authentication securely using environment variables configured in the Cloud.

---

## Git Troubleshooting

### "My `.idea` folder disappeared after a pull!"
**This is intentional.** We have removed `.idea` files from Git because they contain user-specific settings that cause conflicts.
* **Solution:** Restart Android Studio or click "File > Sync Project with Gradle Files". This will regenerate the necessary `.idea` files for your environment. Press the the blue "error" bar if it appears and it will fix the project structure automatically.  

### What NOT to Commit
Our `.gitignore` is configured to block these automatically:
* `node_modules/`
* `.idea/`
* `build/`
* `local.properties`