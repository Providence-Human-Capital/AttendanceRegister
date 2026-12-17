# Attendance Register

The app is built by GitHub. You do not need Android Studio.

1. Open this folder (the one containing `app` and `.github`) in VS Code or Visual Studio.
2. Publish it to GitHub as a **private** repository.
3. On GitHub, open the **Actions** tab and wait for "Build APK" to finish.
4. Open that run, download **AttendanceRegister-apk** under Artifacts, and unzip it to get `app-debug.apk`.
5. Send the APK to the phone, open it, and allow installing from that source.

## How it works

1. **Employees**: add, edit or delete people, or upload an Excel (.xlsx) or CSV file with the headings `Full name`, `ID number` and `Department`. Uploading again updates people by ID number and adds new ones. It never removes anyone.
2. **Attendance**: tap a name to mark the person present. Everyone else is absent. Times are optional. A day is saved when the first name is tapped, so days nobody opens are not counted as absences.
3. **Report**: choose dates and export to Excel.

## Changing the app

To change the app, edit `app/src/main/assets/index.html`, then commit and push. GitHub builds a new APK.

- Keep the repository private and keep `app/app-signing.keystore`. Without that same file, updates will not install over the old app.
- This APK is for installing directly on phones. Google Play needs a separate release build and key.
- Records are kept on the phone only. Export them regularly: uninstalling the app or clearing its data erases them.
