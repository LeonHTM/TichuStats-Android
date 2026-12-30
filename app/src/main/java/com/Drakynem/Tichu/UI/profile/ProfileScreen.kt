//
//ProfileScreen.kt
//TichuStats
//
//Created by Leon on 27.12.2026
//

package com.Drakynem.Tichu.UI.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.vectorResource
import com.Drakynem.Tichu.R
import androidx.compose.ui.text.style.TextAlign
import com.Drakynem.Tichu.BuildConfig
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.Drakynem.Tichu.Services.NetworkService
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

private data class SettingsItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val circle: Color,
    val tint: Color,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(onNavigate: (String) -> Unit = {}) {
    val scope = rememberCoroutineScope()
    val userId by NetworkService.storage.userId.flow.collectAsState(
        initial = null
    )
    val userName by NetworkService.storage.userName.flow.collectAsState(
        initial = "Unknown"
    )

    val groups = listOf(
        listOf(
            SettingsItem(
                "General", "Games, Players and Statistics",
                ImageVector.vectorResource(R.drawable.settings),
                Color(0xFFD9D9D9), Color(0xFF454545)
            ) { onNavigate("general") },

            SettingsItem(
                "Username", "Edit $userName",
                Icons.Filled.Person,
                Color(0xFFC8DAF4), Color(0xFF063E99)
            ) { onNavigate("username") },

            SettingsItem(
                "Friends", "Request and Remove",
                ImageVector.vectorResource(R.drawable.group),
                Color(0xFFC8DAF4), Color(0xFF063E99)
            ) { onNavigate("friends") },

            SettingsItem(
                "Security & Privacy", "Passkeys and Privacy Policy",
                ImageVector.vectorResource(R.drawable.shield),
                Color(0xFFA5E2F4), Color(0xFF054B5A)
            ) { onNavigate("security") },

            SettingsItem(
                "Export & Source Code", "Export, Contact and Source Code",
                ImageVector.vectorResource(R.drawable.download),
                Color(0xFFA5E2F4), Color(0xFF054B5A)
            ) { onNavigate("export") }
        ),
        listOf(
            SettingsItem(
                "Log Out", "Sign out of your account",
                ImageVector.vectorResource(R.drawable.logout),
                Color(0xFFD9D9D9), Color(0xFF454545)
            ) { scope.launch{
                NetworkService.logout(profileId=NetworkService.storage.userId.get(), local=false)
            } },

            SettingsItem(
                "Delete Account", "Permanently delete your account",
                ImageVector.vectorResource(R.drawable.delete),
                MaterialTheme.colorScheme.tertiary,
                MaterialTheme.colorScheme.primary
            ) {  }
        )
    )
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val background = MaterialTheme.colorScheme.surfaceContainer

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = background,
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = background,
                    scrolledContainerColor = background
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item{
                Column(
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .padding(top = 20.dp)
                ){
                    Image(
                        painter = painterResource(R.drawable.pfptest),
                        contentDescription = "Profile picture",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .padding(bottom = 5.dp)
                            .size(110.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        userName,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "1018",
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                    )

                }
            }
            items(groups) { group ->
                SettingsGroup(group)
            }
            item{
                Column(
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Made with ❤️ in Bern",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,

                        )
                    Text(
                        "Version ${BuildConfig.VERSION_NAME} Build ${BuildConfig.VERSION_CODE}",
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,

                    )
                }
            }
        }


    }
}

@Composable
private fun SettingsGroup(items: List<SettingsItem>) {
    Card(
        modifier = Modifier.padding(horizontal = 16.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        items.forEachIndexed { index, item ->
            ListItem(
                modifier = Modifier.clickable {
                    item.onClick()
                },
                leadingContent = {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(item.circle, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            item.icon,
                            contentDescription = null,
                            tint = item.tint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                headlineContent = { Text(item.title) },
                supportingContent = { Text(item.subtitle) },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent
                )
            )

            if (index < items.lastIndex) {
                HorizontalDivider(
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.surfaceContainer
                )
            }
        }
    }
}
