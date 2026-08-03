# Payment Integration Flow Implementation

The goal is to implement the payment flow for SSLCommerz. When the user clicks "Confirm Registration" on the `ConfirmationScreen`, the `SSLCommerzService` will be called to initiate the payment. If successful, the user will be redirected to the payment gateway URL. Upon successful payment (reaching the success URL), the app should navigate to a success screen.

## User Review Required

> [!IMPORTANT]
> The implementation involves a multiplatform WebView component. For Android and iOS, this will be a native WebView. For Desktop and Web, it will involve opening the URL in a browser or redirecting.

## Proposed Changes

### Domain Layer

#### [MODIFY] [SSLCommerzService.kt](file:///D:/Android/projects/AOSP/PaymentIntegration/app/shared/src/commonMain/kotlin/com/mmk/paymentintegration/service/SSLCommerzService.kt)
- Define a constant for `SUCCESS_URL` to be used for interception.

### UI Layer (Common)

#### [NEW] [SuccessScreen.kt](file:///D:/Android/projects/AOSP/PaymentIntegration/app/shared/src/commonMain/kotlin/com/mmk/paymentintegration/ui/screens/SuccessScreen.kt)
- A simple screen to show "Payment Successful".

#### [NEW] [PaymentWebViewScreen.kt](file:///D:/Android/projects/AOSP/PaymentIntegration/app/shared/src/commonMain/kotlin/com/mmk/paymentintegration/ui/screens/PaymentWebViewScreen.kt)
- A screen hosting the `PlatformWebView` that navigates to the `paymentUrl`.

#### [NEW] [PlatformWebView.kt](file:///D:/Android/projects/AOSP/PaymentIntegration/app/shared/src/commonMain/kotlin/com/mmk/paymentintegration/ui/components/PlatformWebView.kt)
- `expect` Composable function to render a WebView and intercept URL changes.

#### [MODIFY] [ConfirmationScreen.kt](file:///D:/Android/projects/AOSP/PaymentIntegration/app/shared/src/commonMain/kotlin/com/mmk/paymentintegration/ui/screens/ConfirmationScreen.kt)
- Observe `viewModel.paymentResponse` and navigate to `PaymentWebViewScreen` when a `paymentUrl` is received.
- Show a loading indicator (CircularProgressIndicator) when the payment is in progress.

### UI Layer (Platform Specific)

#### [NEW] [PlatformWebView.android.kt](file:///D:/Android/projects/AOSP/PaymentIntegration/app/shared/src/androidMain/kotlin/com/mmk/paymentintegration/ui/components/PlatformWebView.android.kt)
- `actual` implementation using Android `WebView` with `WebViewClient` for interception.

#### [NEW] [PlatformWebView.ios.kt](file:///D:/Android/projects/AOSP/PaymentIntegration/app/shared/src/iosMain/kotlin/com/mmk/paymentintegration/ui/components/PlatformWebView.ios.kt)
- `actual` implementation using `WKWebView` with `WKNavigationDelegate` for interception.

#### [NEW] [PlatformWebView.desktop.kt](file:///D:/Android/projects/AOSP/PaymentIntegration/app/shared/src/desktopMain/kotlin/com/mmk/paymentintegration/ui/components/PlatformWebView.desktop.kt)
- `actual` implementation (opening in browser as a fallback if no desktop webview is used).

#### [NEW] [PlatformWebView.wasmJs.kt](file:///D:/Android/projects/AOSP/PaymentIntegration/app/shared/src/wasmJsMain/kotlin/com/mmk/paymentintegration/ui/components/PlatformWebView.wasmJs.kt)
- `actual` implementation (redirecting current page).

## Verification Plan

### Manual Verification
- Deploy to Android Emulator.
- Enter payment details and confirm.
- Verify redirection to SSLCommerz Sandbox.
- Simulate successful payment (or reach the success URL manually if possible in sandbox).
- Verify navigation to `SuccessScreen`.
