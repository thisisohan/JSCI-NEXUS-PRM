# JSCI NEXUS PRM

JSCI NEXUS PRM is an Android companion to [JSCI NEXUS](https://github.com/thisisohan/JSCI-NEXUS). It gives garment production teams access to orders, production entry, stock records, transfers, and reports from their phones.

## Sign-in and workspace menu

| Sign in | Workspace menu |
| --- | --- |
| [<img src="assets/screenshots/native-sign-in.png" width="240" alt="Native Android sign-in screen with username and password fields, Remember me, and password recovery">](assets/screenshots/native-sign-in.png) | [<img src="assets/screenshots/workspace-menu.png" width="240" alt="Navigation drawer for a test workspace with Dashboard, Orders, and Print or save PDF">](assets/screenshots/workspace-menu.png) |
| Sign in with your existing workspace account. | Open the dashboard, orders, or reports from the menu provided by the website. |

*The sign-in and menu captures use test accounts. The role-switch entry in the menu is part of the test workspace.*

## Production dashboard and entry forms

| Dashboard target status | Fabric-to-piece conversion | Report entry |
| --- | --- | --- |
| [<img src="assets/screenshots/dashboard-target-status.png" width="250" alt="Target Status cards for knitting, cutting, and sewing with deadlines and progress bars for produced and sent quantities">](assets/screenshots/dashboard-target-status.png) | [<img src="assets/screenshots/fabric-to-piece-conversion.png" width="250" alt="Cutting form showing available fabric, kilograms used, and pieces produced by size">](assets/screenshots/fabric-to-piece-conversion.png) | [<img src="assets/screenshots/report-entry.png" width="250" alt="Sewing production entry form with size targets, quantities produced, stock, and batch notes">](assets/screenshots/report-entry.png) |
| Compare each department’s production and transfers against its target. | Record how many kilograms of fabric a cutting batch used and how many pieces it produced in each size. | Enter sewing output by size alongside the order target, prior production, and available stock. |

*These three captures use a fictional order and sample quantities rendered with the web app’s own templates and styles. Select an image to view it at full size.*

## Yarn stock and team notices

| Yarn stock | Team notices |
| --- | --- |
| [<img src="assets/screenshots/yarn-stock.png" width="230" alt="Yarn Stock Entry page showing yarn types, stock balances, and outside knitting controls">](assets/screenshots/yarn-stock.png) | [<img src="assets/screenshots/team-notices.png" width="230" alt="Team notice editor with message priority, active status, and expiry controls">](assets/screenshots/team-notices.png) |
| Record yarn receipts, check stock history, and send yarn to outside knitting. | Draft a notice, set its priority, and schedule when it expires. |

## Using Nexus on Android

- **Production and stock.** Open the workspace pages for production entry, stock records, and transfers from the navigation drawer.
- **Reporting.** View production dashboards and department reports with layouts adapted for phone screens. Use Android’s print dialog to print or save a supported page as a PDF.
- **Files and sessions.** Choose files through Android’s file picker and download files from the signed-in workspace. Signing out keeps the selected company ready for the next session.

The app supports Android 10 and later. It uses Kotlin and Jetpack Compose for the native interface and Android WebView for the workspace pages. The existing WordPress site handles sign-in, permissions, and production records.

## Demo source code

These are selected examples from the Android app. The complete app, WordPress integration, dependencies, and Gradle configuration are private.

- [NexusApp.kt](demo%20source%20code/android/NexusApp.kt) shows the native toolbar and the navigation drawer with grouped menu entries.
- [NativeLoginScreen.kt](demo%20source%20code/android/NativeLoginScreen.kt) shows the sign-in form, including field validation, password visibility, and how website sign-in errors appear in the app.
