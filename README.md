# Щоденник справ

Android app: a weekly to-do list styled as a paper diary. You give yourself grades
(1–5 with plus/minus, 0, or no grade), group tasks by your own categories, and see a
"табель" with averages per category for a week or a month.

Built with Kotlin + Jetpack Compose. GitHub Actions builds a debug APK and a release
bundle on every push.

Secrets used by the workflow: `GOOGLE_SERVICES_JSON`, `UPLOAD_KEYSTORE_BASE64`,
`UPLOAD_KEYSTORE_PASSWORD`, `PLAY_SERVICE_ACCOUNT_JSON`.

Release bundles are signed with the upload key (alias `upload`) from the secrets above.
