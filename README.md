# JSCI NEXUS PRM

JSCI NEXUS PRM is an Android companion to [JSCI NEXUS](https://github.com/thisisohan/JSCI-NEXUS). It gives garment production teams access to orders, production entry, stock records, transfers, and reports from their phones.

## Sign-in and workspace menu

| Sign in | Workspace menu |
| --- | --- |
| [<img src="assets/screenshots/native-sign-in.png" width="240" alt="Native Android sign-in screen with username and password fields, Remember me, and password recovery">](assets/screenshots/native-sign-in.png) | [<img src="assets/screenshots/workspace-menu.png" width="240" alt="Navigation drawer for a test workspace with Dashboard, Orders, and Print or save PDF">](assets/screenshots/workspace-menu.png) |
| Sign in with your existing workspace account. | Open the dashboard, orders, or reports from the menu provided by the website. |

*The sign-in and menu captures use test accounts. The role-switch entry in the menu is part of the test workspace.*

## Web app pages on Android

| Yarn stock | Production performance | Team notices |
| --- | --- | --- |
| [<img src="assets/screenshots/yarn-stock.png" width="230" alt="Yarn Stock Entry page showing yarn types, stock balances, and outside knitting controls">](assets/screenshots/yarn-stock.png) | [<img src="assets/screenshots/production-performance.png" width="230" alt="Production Performance report with an order selector, date filters, and line, column, and card views">](assets/screenshots/production-performance.png) | [<img src="assets/screenshots/team-notices.png" width="230" alt="Team notice editor with message priority, active status, and expiry controls">](assets/screenshots/team-notices.png) |
| Record yarn receipts, check stock history, and send yarn to outside knitting. | Filter production by order and date range, then choose a chart or card view. | Draft a notice, set its priority, and schedule when it expires. |

## Using Nexus on Android

- **Production and stock.** Open the workspace pages for production entry, stock records, and transfers from the navigation drawer.
- **Reporting.** View production dashboards and department reports with layouts adapted for phone screens. Use Android’s print dialog to print or save a supported page as a PDF.
- **Files and sessions.** Choose files through Android’s file picker and download files from the signed-in workspace. Signing out keeps the selected company ready for the next session.

The app supports Android 10 and later. It uses Kotlin and Jetpack Compose for the native interface and Android WebView for the workspace pages. The existing WordPress site handles sign-in, permissions, and production records.

## Demo source code

These are selected examples from the Android app. The complete app, WordPress integration, dependencies, and Gradle configuration are private.

- [NexusApp.kt](demo%20source%20code/android/NexusApp.kt) shows the native toolbar and the navigation drawer with grouped menu entries.
- [NativeLoginScreen.kt](demo%20source%20code/android/NativeLoginScreen.kt) shows the sign-in form, including field validation, password visibility, and how website sign-in errors appear in the app.
