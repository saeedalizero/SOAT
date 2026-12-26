# SOAT release signing

SOAT releases must be signed with one long-lived keystore. Do not commit the keystore, its password, or its Base64 text to this repository.

## Create the release keystore once

Run this on a computer you control and keep at least two secure backups of the generated file:

```bash
keytool -genkeypair -v \
  -keystore soat-release.jks \
  -alias soat-release \
  -keyalg RSA -keysize 4096 \
  -validity 10000
```

Use a strong password. Keep the alias, keystore password, key password, and `soat-release.jks` safe. Losing this keystore means future APKs cannot update installations signed with it.

## Add GitHub Actions secrets

In the repository, open **Settings → Secrets and variables → Actions → New repository secret** and add:

| Secret | Value |
| --- | --- |
| `SOAT_KEYSTORE_BASE64` | Base64 text of `soat-release.jks` |
| `SOAT_KEYSTORE_PASSWORD` | Keystore password |
| `SOAT_KEY_ALIAS` | `soat-release` (or the alias you chose) |
| `SOAT_KEY_PASSWORD` | Key password |

On Linux/macOS, copy the Base64 text with:

```bash
base64 < soat-release.jks | tr -d '\n'
```

On PowerShell:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes(".\soat-release.jks"))
```

Never paste the keystore or passwords into a commit, issue, or pull request.

## Build and release behavior

- Pull requests always build a debug APK for CI validation. It is a preview only and must not be used as an update package.
- A signed release APK is built only when all four secrets are present.
- GitHub Releases contain only the signed `app-release.apk` and its SHA-256 checksum. An unsigned APK is never published as an installable release.
- Keep using the exact same keystore for every later version.

## One-time migration note

Earlier SOAT GitHub releases published CI-generated debug APKs. Their signing certificate was not backed up. Android requires an app update to use the same signing key as the installed app. Therefore, an installation from those old debug builds cannot be updated in place with a newly created persistent release key. A one-time migration to the persistent signing identity is required; after that migration, subsequent releases can update without uninstalling.
