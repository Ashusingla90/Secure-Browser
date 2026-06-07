package com.example.securebrowser.ui.screens

import android.graphics.Bitmap
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.*
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.securebrowser.viewmodel.BrowserViewModel
import com.example.securebrowser.viewmodel.HistoryViewModel

@Composable
fun WebViewScreen(
    url: String,
    browserViewModel: BrowserViewModel,
    historyViewModel: HistoryViewModel ,
    onBack: () -> Unit,
    onClose: () -> Unit
) {

    var webView by remember { mutableStateOf<WebView?>(null) }
    var progress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var displayUrl by remember { mutableStateOf(url) }
    var hasError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    BackHandler {
        if (webView?.canGoBack() == true) {
            webView?.goBack()
        } else {
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        TopAppBar(webView, displayUrl, onBack, onClose, browserViewModel)


        // ── 2. PROGRESS BAR ───────────────────────
        if (isLoading) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary
            )
        }

        // ── 3. ERROR SCREEN ───────────────────────
        if (hasError) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Text(
                        text = "⚠️",
                        fontSize = 48.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Page Load Failed",
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = {
                        hasError = false
                        webView?.reload()
                    }) {
                        Text("Retry")
                    }
                }
            }
        }

        // ── 4. WEBVIEW ────────────────────────────
        AndroidView(
            factory = { context ->
                WebView(context).apply {

                    // Settings
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true

                    // Page events
                    webViewClient = object : WebViewClient() {

                        override fun onPageStarted(
                            view: WebView?,
                            url: String?,
                            favicon: Bitmap?
                        ) {
                            super.onPageStarted(view, url, favicon)
                            isLoading = true
                            hasError = false
                            url?.let {
                                displayUrl = it
                                browserViewModel.updateCurrentUrl(it)
                            }
                        }

                        override fun onPageFinished(
                            view: WebView?,
                            url: String?
                        ) {
                            super.onPageFinished(view, url)
                            isLoading = false
                            url?.let {
                                displayUrl = it
                                browserViewModel.updateCurrentUrl(it)
                                browserViewModel.updatePageTitle(
                                    view?.title?: it
                                )

                                historyViewModel.saveToHistory(
                                    url = it,
                                    title = view?.title ?: it
                                )
                            }
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            super.onReceivedError(view, request, error)
                            // Sirf main page ka error dikhao
                            if (request?.isForMainFrame == true) {
                                isLoading = false
                                hasError = true
                                errorMessage = error?.description?.toString()
                                    ?: "No internet connection"
                            }
                        }
                    }

                    // Progress tracking
                    webChromeClient = object : android.webkit.WebChromeClient() {
                        override fun onProgressChanged(
                            view: WebView?,
                            newProgress: Int
                        ) {
                            progress = newProgress
                        }
                    }

                    // URL load karo
                    loadUrl(url)

                    // Reference save karo back navigation ke liye
                    webView = this
                }
            },
            modifier = Modifier.fillMaxSize()
        )


    }


}

@Composable
fun TopAppBar(
    webView: WebView?,
    displayUrl: String,
    onBack: () -> Unit,
    onClose: () -> Unit,
    browserViewModel: BrowserViewModel
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back Button
        IconButton(onClick = {
            if (webView?.canGoBack() == true) {
                webView.goBack()
            } else {
                onBack()
            }
        }) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }

        // URL Display
        Surface(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = displayUrl,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Close Button
        IconButton(onClick = {
            browserViewModel.clearHomeUrl()
            onClose()
        }) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

