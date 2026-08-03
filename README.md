# PaymentIntegration (KMP)

A cross-platform payment integration solution built using **Kotlin Multiplatform (KMP)** and **Compose Multiplatform**. This project demonstrates a seamless checkout experience with **SSLCommerz** integration, supporting Android, iOS, Desktop, and Web targets.

## 🚀 Features
- **Secure Checkout**: Full integration with SSLCommerz payment gateway.
- **Cross-Platform UI**: Unified design system using Compose Multiplatform.
- **Dynamic Theming**: Support for Light and Dark modes with a teal/navy accent.
- **Navigation**: Clean screen flow managed by Voyager.
- **Receipt Generation**: Success screens with downloadable payment receipts.
- **DI & State**: Dependency injection with Koin and reactive state management.

## 🛠 Tech Stack
- **Language**: Kotlin
- **UI Framework**: Compose Multiplatform
- **Navigation**: Voyager
- **Dependency Injection**: Koin
- **Networking**: Ktor Client
- **Targets**: Android, iOS, Desktop (JVM), Web (Wasm/JS)

## 📁 Project Structure
- `/app/shared`: Common UI and business logic (SSLCommerz service, ViewModels, Themes).
- `/app/androidApp`: Android-specific entry point and configuration.
- `/app/desktopApp`: Desktop application wrapper.
- `/app/webApp`: Web implementation (Wasm & JS).
- `/server`: Ktor-based backend for handling secure payment callbacks.

## ⚙️ Setup
1. **SSLCommerz Credentials**: Update your API credentials in `SSLCommerzService.kt`.
2. **Environment**: Ensure you have the latest Android Studio and Kotlin Multiplatform plugins installed.
3. **Run**:
  - Android: `./gradlew :app:androidApp:assembleDebug`
  - Desktop: `./gradlew :app:desktopApp:run`
  - Server: `./gradlew :server:run`

---
*Developed as a modern payment integration showcase.*