# Get the APK without Android Studio (no commands, browser only)

1. Create a free account at https://github.com and click **New repository** (any name, Private is fine). Tick "Add a README" or leave empty.
2. Unzip `DriveMate-project.zip` on your PC. Open the repository page, click **Add file ▸ Upload files**, and drag in **everything inside the `DriveMate` folder**
   (including the hidden `.github` folder). Click **Commit changes**.
   - If the `.github` folder is missing after upload: **Add file ▸ Create new file**, type the name `.github/workflows/build-apk.yml`
     and paste the contents of that file from the zip.
3. Open the **Actions** tab and wait about 5-10 minutes for "Build DriveMate APK" to turn green
   (if asked, click "I understand my workflows, enable them"; you can also press **Run workflow**).
4. Download the APK:
   - **Releases** (right side of the repo page) ▸ latest `DriveMate build N` ▸ `DriveMate-debug.apk`, or
   - open the finished Actions run ▸ **Artifacts** ▸ `DriveMate-APKs`.
5. Copy the APK to the head unit (USB/SD) and install it. If the build is red, open the failed step and send me the error text; I will fix it.
