# NexusPRM

NexusPRM is an Android companion to [JSCI NEXUS](https://github.com/thisisohan/JSCI-NEXUS). It gives garment production teams access to orders, production entry, stock records, transfers, and reports from the company workspace they already use.

## From setup to the workspace

| Connect to the company | Sign in | Find a workflow |
| --- | --- | --- |
| [<img src="assets/screenshots/company-setup.png" width="230" alt="NexusPRM setup screen with a company website field and a Connect to workspace button">](assets/screenshots/company-setup.png) | [<img src="assets/screenshots/native-sign-in.png" width="230" alt="Native Android sign-in screen with username and password fields, Remember me, and password recovery">](assets/screenshots/native-sign-in.png) | [<img src="assets/screenshots/workspace-menu.png" width="230" alt="Navigation drawer for Fixture Company with Dashboard, Orders, and Print or save PDF">](assets/screenshots/workspace-menu.png) |
| Enter the company website once. The app remembers it after a successful connection. | Use an existing company account in the native Android sign-in screen. | Open the dashboard, orders, or reports from the menu provided by the company website. |

*These development captures show test workspaces. The menu includes a role-switch entry used to test how it updates when access changes.*

## Using Nexus on Android

- **Production and stock.** Open the workspace pages for production entry, stock records, and transfers from the navigation drawer.
- **Reporting.** View production dashboards and department reports with layouts adapted for phone screens. Use Android’s print dialog to print or save a supported page as a PDF.
- **Files and sessions.** Choose files through Android’s file picker and download files from the signed-in workspace. Signing out keeps the selected company ready for the next session.

The app supports Android 10 and later. It uses Kotlin and Jetpack Compose for the native interface and Android WebView for the workspace pages. The existing WordPress site handles sign-in, permissions, and production records.

## Demo source code

These are selected examples from NexusPRM. The complete app, WordPress integration, dependencies, and Gradle configuration are private.

- [NexusApp.kt](demo%20source%20code/android/NexusApp.kt) shows how the app displays company setup, the native toolbar, and the navigation drawer with grouped menu entries.
- [NativeLoginScreen.kt](demo%20source%20code/android/NativeLoginScreen.kt) shows the sign-in form, including field validation, password visibility, and how website sign-in errors appear in the app.
