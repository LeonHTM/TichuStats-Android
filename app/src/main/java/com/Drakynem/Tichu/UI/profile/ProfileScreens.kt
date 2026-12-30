//
//ProfileScreen.kt
//TichuStats
//
//Created by Leon on 30.12.2026
//

package com.Drakynem.Tichu.UI.profile

import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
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
import com.Drakynem.Tichu.Logic.Profile
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.selection.toggleable
import com.Drakynem.Tichu.Logic.SortBy
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState


@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun generalScreen(
    defaultTarget: Int,
    showPingus: Boolean,
    onShowPingusChange: (Boolean) -> Unit,
    dragMode: Boolean,
    onDragModeChange: (Boolean) -> Unit,
    showPlayers: Boolean,
    onShowPlayersChange: (Boolean) -> Unit,
    sortPlayers: SortBy,
    sortStatistics: SortBy,
    onNavigate: (String) -> Unit
){
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val background = MaterialTheme.colorScheme.surfaceContainer


    Scaffold(
        //modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = background,

    ) { padding ->
        Column(modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(padding)){
            Text(
                text = "Games",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 25.dp,bottom=10.dp)
            )
            Card(
                modifier = Modifier
                    .padding(horizontal = 16.dp),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                ListItem(
                    modifier = Modifier.clickable {
                        onNavigate("defaultTarget")
                    },
                    headlineContent = { Text("Default Target") },
                    supportingContent = { Text("$defaultTarget") },
                    colors = ListItemDefaults.colors(
                        containerColor = Color.Transparent,
                        supportingColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                HorizontalDivider(
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.surfaceContainer
                )
                ListItem(
                    modifier = Modifier.toggleable(
                        value = showPingus,
                        role = Role.Switch,
                        onValueChange = onShowPingusChange
                    ),
                    headlineContent = { Text("Show drunken Pingus") },
                    supportingContent = { Text("Appear in Games and Statistics.") },
                    trailingContent = { Switch(checked = showPingus, onCheckedChange = null) },
                    colors = ListItemDefaults.colors(
                        containerColor = Color.Transparent,
                        supportingColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                HorizontalDivider(
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.surfaceContainer
                )
                ListItem(
                    modifier = Modifier.toggleable(
                        value = dragMode,
                        role = Role.Switch,
                        onValueChange = onDragModeChange
                    ),
                    headlineContent = { Text("Drag Mode") },
                    supportingContent = { Text("Drag Players when entering a round.") },
                    trailingContent = { Switch(checked = dragMode, onCheckedChange = null) },
                    colors = ListItemDefaults.colors(
                        containerColor = Color.Transparent,
                        supportingColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

            }
            Text(
                text = "Players",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 35.dp,start = 25.dp,bottom=10.dp)
            )
            Card(
                modifier = Modifier
                    .padding(horizontal = 16.dp),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                ListItem(
                    modifier = Modifier.toggleable(
                        value = showPlayers,
                        role = Role.Switch,
                        onValueChange = onShowPlayersChange
                    ),
                    headlineContent = { Text("Show All Players") },
                    supportingContent = { Text("Show PLlayers even if they are not available ") },
                    trailingContent = { Switch(checked = showPlayers, onCheckedChange = null) },
                    colors = ListItemDefaults.colors(
                        containerColor = Color.Transparent,
                        supportingColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                HorizontalDivider(
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.surfaceContainer
                )
                ListItem(
                    modifier = Modifier.clickable {
                        onNavigate("sortPlayers")
                    },
                    headlineContent = { Text("Sort Players by") },
                    supportingContent = { if (sortPlayers == SortBy.valueDown){
                        Text("Ranking (High-Low)")
                    }else if (sortPlayers == SortBy.valueUp){
                        Text("Ranking (Low-High)")
                    }else if (sortPlayers == SortBy.nameDown){
                        Text("Alphabetical (A-Z)")
                    }else{
                        Text("Alphabetical (Z-A)")
                    } },
                    colors = ListItemDefaults.colors(
                        containerColor = Color.Transparent,
                        supportingColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
            Text(
                text = "Statistics",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 35.dp,start = 25.dp,bottom=10.dp)
            )
            Card(
                modifier = Modifier
                    .padding(horizontal = 16.dp),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                ListItem(
                    modifier = Modifier.clickable {
                        onNavigate("sortStatistics")
                    },
                    headlineContent = { Text("Sort Statistics by") },
                    supportingContent = { if (sortStatistics == SortBy.valueDown){
                        Text("Ranking (High-Low)")
                    }else if (sortPlayers == SortBy.valueUp){
                        Text("Ranking (Low-High)")
                    }else if (sortPlayers == SortBy.nameDown){
                        Text("Alphabetical (A-Z)")
                    }else{
                        Text("Alphabetical (Z-A)")
                    } },
                    colors = ListItemDefaults.colors(
                        containerColor = Color.Transparent,
                        supportingColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }


            Text(
                text = "How to play?",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 35.dp,start = 25.dp,bottom=10.dp)
            )
            Card(
                modifier = Modifier
                    .padding(horizontal = 16.dp),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                ListItem(
                    modifier = Modifier.clickable {
                        onNavigate("howTo")
                    },
                    headlineContent = { Text("Official Tichu Rules") },
                    supportingContent = { Text("By Fata Morgana") },
                    colors = ListItemDefaults.colors(
                        containerColor = Color.Transparent,
                        supportingColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            }

    }
    }
@Composable
fun friendsScreen(){

}
@Composable
fun securityScreen(){

}
@Composable
fun exportScreen(){

}

@Composable
fun DefaultTargetScreen(defaultTarget: Int, onSelect: (Int) -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,

        ) { padding ->
        Column() {
            Card(

                modifier = Modifier
                    //.padding(padding)
                    .padding(horizontal = 16.dp),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                val targets = listOf(250, 500, 1000, 2000, 10000)
                targets.forEachIndexed { index, target ->
                    ListItem(
                        modifier = Modifier.selectable(
                            selected = target == defaultTarget,
                            role = Role.RadioButton,
                            onClick = { onSelect(target) }
                        ),
                        headlineContent = {
                            Row(
                                modifier = Modifier.padding(vertical = 15.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    modifier = Modifier.padding(end = 10.dp),
                                    selected = target == defaultTarget,
                                    onClick = null
                                )
                                Text("$target Points")

                            }
                        }
                    )
                    if (index < targets.lastIndex) {
                        HorizontalDivider(
                            thickness = 2.dp,
                            color = MaterialTheme.colorScheme.surfaceContainer
                        )
                    }
                }
            }
            Text(
                "A regular Tichu game has a Target of 1000. Elo scales with points.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top=10.dp)
            )
        }

    }
}


@Composable
fun sortPlayersScreen(sortPlayers: SortBy, onSelect: (SortBy) -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,

        ) { padding ->
        Column() {
            Card(

                modifier = Modifier
                    //.padding(padding)
                    .padding(horizontal = 16.dp),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                val options = listOf(SortBy.nameDown,SortBy.nameUp,SortBy.valueDown,SortBy.valueUp)
                options.forEachIndexed { index, option ->
                    ListItem(
                        modifier = Modifier.selectable(
                            selected = option == sortPlayers,
                            role = Role.RadioButton,
                            onClick = { onSelect(option) }
                        ),
                        headlineContent = {
                            Row(
                                modifier = Modifier.padding(vertical = 15.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    modifier = Modifier.padding(end = 10.dp),
                                    selected = option == sortPlayers,
                                    onClick = null
                                )
                                if (option == SortBy.valueDown){
                                    Text("Ranking (High-Low)")
                                }else if (option == SortBy.valueUp){
                                    Text("Ranking (Low-High)")
                                }else if (option == SortBy.nameDown){
                                    Text("Alphabetical (A-Z)")
                                }else{
                                    Text("Alphabetical (Z-A)")
                                }

                            }
                        }
                    )
                    if (index < options.lastIndex) {
                        HorizontalDivider(
                            thickness = 2.dp,
                            color = MaterialTheme.colorScheme.surfaceContainer
                        )
                    }
                }
            }
            Text(
                "Players appear sorted when adding them to a game, adding them to a comparizon or adding them as a friend.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top=10.dp)
            )

        }

    }
}

@Composable
fun sortStatisticsScreen(sortStatisics: SortBy, onSelect: (SortBy) -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,

        ) { padding ->
        Column() {
            Card(

                modifier = Modifier
                    //.padding(padding)
                    .padding(horizontal = 16.dp),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                val options = listOf(SortBy.nameDown,SortBy.nameUp,SortBy.valueDown,SortBy.valueUp)
                options.forEachIndexed { index, option ->
                    ListItem(
                        modifier = Modifier.selectable(
                            selected = option == sortStatisics,
                            role = Role.RadioButton,
                            onClick = { onSelect(option) }
                        ),
                        headlineContent = {
                            Row(
                                modifier = Modifier.padding(vertical = 15.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    modifier = Modifier.padding(end = 10.dp),
                                    selected = option == sortStatisics,
                                    onClick = null
                                )
                                if (option == SortBy.valueDown){
                                    Text("Value (High-Low)")
                                }else if (option == SortBy.valueUp){
                                    Text("Value (Low-High)")
                                }else if (option == SortBy.nameDown){
                                    Text("Alphabetical (A-Z)")
                                }else{
                                    Text("Alphabetical (Z-A)")
                                }

                            }
                        }
                    )
                    if (index < options.lastIndex) {
                        HorizontalDivider(
                            thickness = 2.dp,
                            color = MaterialTheme.colorScheme.surfaceContainer
                        )
                    }
                }
            }
            /*Text(
                "Players appear sorted when adding them to a game, adding them to a comparizon or adding them as a friend.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top=10.dp)
            )*/

        }

    }
}