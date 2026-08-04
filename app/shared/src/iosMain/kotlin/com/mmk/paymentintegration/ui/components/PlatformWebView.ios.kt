package com.mmk.paymentintegration.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.interop.UIKitView
import platform.WebKit.WKWebView
import platform.WebKit.WKNavigationDelegateProtocol
import platform.WebKit.WKNavigation
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequest
import platform.darwin.NSObject
import kotlinx.cinterop.ExperimentalForeignApi

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun PlatformWebView(
    url: String,
    onUrlChange: (String) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier
) {
    UIKitView(
        modifier = modifier,
        factory = {
            val webView = WKWebView()
            webView.navigationDelegate = object : NSObject(), WKNavigationDelegateProtocol {
                override fun webView(webView: WKWebView, didFinishNavigation: WKNavigation?) {
                    webView.URL?.absoluteString?.let { onUrlChange(it) }
                }

                @Suppress("CONFLICTING_OVERLOADS")
                override fun webView(
                    webView: WKWebView,
                    didFailNavigation: WKNavigation?,
                    withError: platform.Foundation.NSError
                ) {
                    onError(withError.localizedDescription)
                }

                @Suppress("CONFLICTING_OVERLOADS")
                override fun webView(
                    webView: WKWebView,
                    didFailProvisionalNavigation: WKNavigation?,
                    withError: platform.Foundation.NSError
                ) {
                    onError(withError.localizedDescription)
                }

                override fun webView(
                    webView: WKWebView,
                    decidePolicyForNavigationAction: platform.WebKit.WKNavigationAction,
                    decisionHandler: (platform.WebKit.WKNavigationActionPolicy) -> Unit
                ) {
                    decidePolicyForNavigationAction.request.URL?.absoluteString?.let { onUrlChange(it) }
                    decisionHandler(platform.WebKit.WKNavigationActionPolicy.WKNavigationActionPolicyAllow)
                }
            }
            webView.loadRequest(NSURLRequest(NSURL(string = url)))
            webView
        },
        update = {
            // webView.loadRequest(NSURLRequest(NSURL(string = url)))
        }
    )
}
