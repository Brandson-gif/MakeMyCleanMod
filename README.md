# Windows PC Doctor

Diagnostics and approved repairs for Windows 11 (SFC, DISM, CHKDSK, Windows Update, driver list).

## Build on GitHub
1. Unzip this archive on your PC.
2. Create a GitHub repository and upload the **contents** of the `Windows-PC-Doctor` folder (not the ZIP). Check that `.github/workflows/build.yml` is there.
3. Open **Actions > Build > Run workflow** (it also runs on every push to `main`).
4. Open the finished run and download **WindowsPCDoctor-win-x64** under Artifacts.
5. Optional: push a tag such as `v1.0.0` to create a Release.

## Run
Extract the download, right-click `WindowsPCDoctor.exe` > **Run as administrator**. The exe is unsigned, so SmartScreen may warn.

Logs: `%LocalAppData%\WindowsPCDoctor`

## Limitations
- SFC results are recognised on English Windows; otherwise the raw output is shown.
- Driver updates come only from Windows Update. Manufacturer websites are not checked.
- Restore points require System Protection to be enabled.
- Updates are installed one at a time; there is no batch install.
