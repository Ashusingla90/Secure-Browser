package com.example.securebrowser.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securebrowser.R
import com.example.securebrowser.ui.theme.ButtonColor
import com.example.securebrowser.viewmodel.AuthViewModel
import com.example.securebrowser.viewmodel.BrowserViewModel
import kotlinx.coroutines.*
import kotlin.time.Duration.Companion.milliseconds


@Composable
fun HomeScreen(
    browserViewModel: BrowserViewModel,
    authViewModel: AuthViewModel ,
    onNavigateToHistory: () -> Unit,
    onLogout: () -> Unit,
    onOpenUrl: (String) -> Unit
) {

    var backPressedOnce by remember { mutableStateOf(false) }
    val context = LocalContext.current

    BackHandler {
        if (backPressedOnce) {
            (context as Activity).finish()
        } else {
            backPressedOnce = true
            Toast.makeText(
                context,
                "Press back again to exit",
                Toast.LENGTH_SHORT
            ).show()

            // 2 second baad reset karo
            CoroutineScope(Dispatchers.Main).launch {
                delay(2000.milliseconds)
                backPressedOnce = false
            }
        }
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                authViewModel= authViewModel,
                onLogout = onLogout,
                onHistoryClicked = onNavigateToHistory
            )
        }
    ) { padding ->

        HomeContent(
            modifier = Modifier.padding(padding),
            onOpenUrl = onOpenUrl,
            browserViewModel = browserViewModel
        )
    }
}

@Composable
fun TopAppBar(
    authViewModel: AuthViewModel ,
    onLogout: () -> Unit,
    onHistoryClicked: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Image(
            painter = painterResource(R.drawable.home_logo),
            contentDescription = null,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "WebToNative",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "by Orufy",
                color = MaterialTheme.colorScheme.secondary,
                fontSize = 14.sp
            )
        }

        IconButton(
            onClick = { onHistoryClicked() },
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Icon(
                imageVector = Icons.Default.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        IconButton(
            onClick = {
                authViewModel.signOut()
                onLogout() },
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Icon(
                imageVector = Icons.Default.Logout,
                contentDescription = "Logout",
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun HomeContent(
    modifier: Modifier = Modifier,
    onOpenUrl: (String) -> Unit,
    browserViewModel: BrowserViewModel
) {

    val homeUrl by browserViewModel.homeUrl.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp)
            .imePadding()
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        BannerSlider()

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Website URL",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        UrlInput(url = homeUrl, onUrlChanged = { browserViewModel.updateHomeUrl(it) })

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "We'll wrap it into a native & ios app.",
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                if (homeUrl.isNotBlank()){
                    onOpenUrl(homeUrl)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ButtonColor,
                contentColor = Color.White
            )
        ) {
            Row() {

                Text(
                    text = "Open App ",
                    fontSize = 18.sp
                )

                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null
                )
            }
        }

    }
}


@Composable
fun BannerSlider(modifier: Modifier = Modifier) {
    val banners = listOf(
        R.drawable.banner,
        R.drawable.banner,
        R.drawable.banner
    )

    val pageState = rememberPagerState(
        pageCount = { banners.size }
    )

    Column() {

        HorizontalPager(
            state = pageState,
            modifier = Modifier.fillMaxWidth()
        ) { page ->

            BannerCard(bannerRes = banners[page])

        }

        Spacer(modifier = Modifier.height(12.dp))

        BannerIndicator(totalDots = banners.size, selectedIndex = pageState.currentPage)
    }


}

@Composable
fun BannerCard(bannerRes: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {

        Column {

            Image(
                painter = painterResource(bannerRes),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(18.dp)
            ) {

                Text(
                    text = "NATIVE UI BUILDER",
                    color = MaterialTheme.colorScheme.secondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Design native screens, no code",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Compose splash, tabs and menus with a visual editor.",
                    color = MaterialTheme.colorScheme.secondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
fun BannerIndicator(totalDots: Int, selectedIndex: Int) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {

        repeat(totalDots) { index ->

            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .height(8.dp)
                    .width(
                        if (index == selectedIndex) {
                            32.dp
                        } else {
                            8.dp
                        }
                    )
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (index == selectedIndex) {
                            Color(0XFF4274F4)
                        } else {
                            Color.Gray
                        }
                    )
            )

        }
    }
}

@Composable
fun UrlInput(
    url: String,
    onUrlChanged: (String) -> Unit
) {

    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()


    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        OutlinedTextField(
            value = url,
            onValueChange = { onUrlChanged(it) },
            modifier = Modifier.weight(1f),

            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
            },

            placeholder = {
                Text(
                    "https://yourwebsite.com",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
            },
            trailingIcon = {
                Button(
                    onClick = {
                        scope.launch {
                            val clipEntry = clipboard.getClipEntry()
                            val text = clipEntry?.clipData?.getItemAt(0)?.text?.toString()
                            if (!text.isNullOrBlank()) {
                                onUrlChanged(text)
                            }
                        }
                    },
                    modifier = Modifier.padding(6.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {

                    Icon(
                        imageVector = Icons.Default.ContentPaste,
                        contentDescription = "Paste",
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Paste", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)

                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }
}