package com.example

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Message
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

private const val MOBILE_USER_AGENT_SUFFIX = " VelluneAndroidApp/1.0"
private const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36 VelluneAndroidApp/1.0"

class WebViewController {
    internal var webView: WebView? = null
    internal var defaultUserAgent: String? = null

    fun reload() {
        webView?.reload()
    }

    fun goBack(): Boolean {
        val wv = webView ?: return false
        return if (wv.canGoBack()) {
            wv.goBack()
            true
        } else {
            false
        }
    }

    fun goForward(): Boolean {
        val wv = webView ?: return false
        return if (wv.canGoForward()) {
            wv.goForward()
            true
        } else {
            false
        }
    }

    fun loadUrl(url: String) {
        webView?.loadUrl(url)
    }

    fun clearCacheAndStorage(onComplete: () -> Unit) {
        webView?.clearCache(true)
        webView?.clearHistory()
        CookieManager.getInstance().removeAllCookies {
            CookieManager.getInstance().flush()
            onComplete()
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun RememberedVelluneWebView(
    controller: WebViewController,
    initialUrl: String,
    pendingLoadUrl: String?,
    isDesktopMode: Boolean,
    zoomPercent: Int,
    onPendingUrlConsumed: () -> Unit,
    onPageStarted: (String) -> Unit,
    onPageFinished: (url: String, title: String?, canGoBack: Boolean, canGoForward: Boolean) -> Unit,
    onProgressChanged: (progress: Int, canGoBack: Boolean, canGoForward: Boolean) -> Unit,
    onWebError: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentOnPageStarted by rememberUpdatedState(onPageStarted)
    val currentOnPageFinished by rememberUpdatedState(onPageFinished)
    val currentOnProgressChanged by rememberUpdatedState(onProgressChanged)
    val currentOnWebError by rememberUpdatedState(onWebError)

    var filePathCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        val callback = filePathCallback
        filePathCallback = null
        if (uris.isNotEmpty()) {
            callback?.onReceiveValue(uris.toTypedArray())
        } else {
            callback?.onReceiveValue(null)
        }
    }

    val webViewInstance = remember {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )

            val cookieManager = CookieManager.getInstance()
            cookieManager.setAcceptCookie(true)
            cookieManager.setAcceptThirdPartyCookies(this, true)

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                allowFileAccess = true
                allowContentAccess = true
                loadWithOverviewMode = true
                useWideViewPort = true
                builtInZoomControls = true
                displayZoomControls = false
                setSupportZoom(true)
                javaScriptCanOpenWindowsAutomatically = true
                mediaPlaybackRequiresUserGesture = false
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                cacheMode = WebSettings.LOAD_DEFAULT
                controller.defaultUserAgent = userAgentString
                userAgentString = (controller.defaultUserAgent ?: "") + MOBILE_USER_AGENT_SUFFIX
            }

            setDownloadListener(
                DownloadListener { url, _, _, _, _ ->
                    if (!url.isNullOrBlank()) {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        } catch (_: Exception) {
                        }
                    }
                }
            )

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val targetUri = request?.url ?: return false
                    val scheme = targetUri.scheme?.lowercase() ?: return false

                    if (scheme == "http" || scheme == "https") {
                        return false
                    }

                    return try {
                        val intent = Intent(Intent.ACTION_VIEW, targetUri).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                        true
                    } catch (_: Exception) {
                        true
                    }
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    currentOnPageStarted(url ?: initialUrl)
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    CookieManager.getInstance().flush()
                    currentOnPageFinished(
                        url ?: initialUrl,
                        view?.title,
                        view?.canGoBack() ?: false,
                        view?.canGoForward() ?: false
                    )
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true) {
                        val desc = error?.description?.toString()
                        currentOnWebError(desc)
                    }
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    super.onProgressChanged(view, newProgress)
                    currentOnProgressChanged(
                        newProgress,
                        view?.canGoBack() ?: false,
                        view?.canGoForward() ?: false
                    )
                }

                override fun onPermissionRequest(request: PermissionRequest?) {
                    request?.grant(request.resources)
                }

                override fun onShowFileChooser(
                    webView: WebView?,
                    filePathCallbackParam: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?
                ): Boolean {
                    filePathCallback?.onReceiveValue(null)
                    filePathCallback = filePathCallbackParam
                    return try {
                        val acceptTypes = fileChooserParams?.acceptTypes
                        val mimeType = acceptTypes?.firstOrNull { it.isNotBlank() } ?: "*/*"
                        filePickerLauncher.launch(mimeType)
                        true
                    } catch (_: Exception) {
                        filePathCallback = null
                        false
                    }
                }

                override fun onCreateWindow(
                    view: WebView?,
                    isDialog: Boolean,
                    isUserGesture: Boolean,
                    resultMsg: Message?
                ): Boolean {
                    val hitTestResult = view?.hitTestResult
                    val data = hitTestResult?.extra
                    if (!data.isNullOrBlank()) {
                        view.loadUrl(data)
                        return false
                    }
                    return false
                }
            }

            controller.webView = this
            loadUrl(initialUrl)
        }
    }

    LaunchedEffect(pendingLoadUrl) {
        if (!pendingLoadUrl.isNullOrBlank()) {
            webViewInstance.loadUrl(pendingLoadUrl)
            onPendingUrlConsumed()
        }
    }

    LaunchedEffect(isDesktopMode) {
        val baseUa = controller.defaultUserAgent ?: webViewInstance.settings.userAgentString
        val desiredUa = if (isDesktopMode) {
            DESKTOP_USER_AGENT
        } else {
            baseUa + MOBILE_USER_AGENT_SUFFIX
        }
        if (webViewInstance.settings.userAgentString != desiredUa) {
            webViewInstance.settings.userAgentString = desiredUa
            webViewInstance.reload()
        }
    }

    LaunchedEffect(zoomPercent) {
        if (webViewInstance.settings.textZoom != zoomPercent) {
            webViewInstance.settings.textZoom = zoomPercent
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            filePathCallback?.onReceiveValue(null)
            filePathCallback = null
        }
    }

    AndroidView(
        factory = {
            (webViewInstance.parent as? ViewGroup)?.removeView(webViewInstance)
            webViewInstance
        },
        modifier = modifier
    )
}
