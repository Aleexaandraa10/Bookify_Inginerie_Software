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

## How to Run the Backend (Server)
The backend logic is located inside the `BookifyApp/bookify-backend` folder.

1.  Open your terminal.
2.  Navigate to the backend directory:
    ```bash
    cd BookifyApp/bookify-backend
    ```
3.  Install dependencies (required after first clone or whenever dependencies change):
    ```bash
    npm install
    ```
    *(Note: `node_modules` is ignored in Git to save space and prevent conflicts. You must run this command locally.)*
4.  Start the server:
    ```bash
    npm start
    ```

---

## Git Troubleshooting

### "My `.idea` folder disappeared after a pull!"
**This is intentional.** We have removed `.idea` files from Git because they contain user-specific settings (like window layout and local paths) that cause conflicts between team members.
* **Solution:** Simply restart Android Studio or click "File > Sync Project with Gradle Files". The IDE will regenerate a fresh, clean `.idea` folder for you automatically.

### "I don't see `node_modules`!"
**This is intentional.**
* **Solution:** Run `npm install` in the backend folder.

### What NOT to Commit
Our `.gitignore` is configured to block these automatically, but please ensure you never force-add:
* `node_modules/`
* `.idea/`
* `build/` (and `app/build/`)
* `local.properties` (contains your local SDK path)

---

## Tech Stack
* **Android:** Kotlin, Jetpack Compose.
* **Backend:** Node.js, Express.
* **Architecture:** MVVM (Model-View-ViewModel).