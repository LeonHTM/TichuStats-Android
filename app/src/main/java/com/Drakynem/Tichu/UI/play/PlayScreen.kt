//
//PlayScreen.kt
//TichuStats
//
//Created by Leon on 27.12.2026
//

package com.Drakynem.Tichu.UI.play

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Drakynem.Tichu.R
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.Drakynem.Tichu.Services.NetworkService


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayScreen() {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val background = MaterialTheme.colorScheme.surfaceContainer

    Scaffold(
        modifier = Modifier,
        containerColor = background,
        topBar = {
            TopAppBar(
                title = { Text("Play") },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = background,
                    scrolledContainerColor = background
                )
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(bottom=20.dp)
        ) {
            // background
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "VS",
                    fontSize = 120.sp,
                    lineHeight = 120.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Target: 1000",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.offset(y = (-15).dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 16.dp)
            ) {
                Team1Header()
                Team1()
                Spacer(Modifier.weight(1f))
                Team2Header()
                Team2()

            }
            SmallFloatingActionButton(
                onClick = { /* secondary action */ },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(y = 15.dp)
                    .padding(start=16.dp),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        ,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        ImageVector.vectorResource(id = R.drawable.list_alt),
                        modifier= Modifier
                            .padding(end=5.dp),
                        contentDescription = "Secondary action"
                    )
                    Text("Edit Round")
                }
            }
            SmallFloatingActionButton(
                onClick = { /* secondary action */ },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(y = 15.dp)
                    .padding(end=16.dp),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        ImageVector.vectorResource(id = R.drawable.add),
                        modifier= Modifier
                            .padding(end=5.dp),
                        contentDescription = "Secondary action",
                    )
                    Text("Add Round")
                }
            }
        }
    }
}

@Composable
private fun Team1Header(){
    Row(
        modifier = Modifier
            .padding(horizontal = 30.dp)
            .padding(bottom = 10.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,

        ){
        Text(
            "Team 1",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.weight(1f))
        Text(
            "265",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}
@Composable
private fun Team1() {


    val userId by NetworkService.storage.userId.flow.collectAsState(
        initial = null
    )
    val userName by NetworkService.storage.userName.flow.collectAsState(
        initial = "Unknown"
    )
    val profiles by NetworkService.profiles.collectAsStateWithLifecycle()
    val userProfile = profiles.find { it.id == userId }

    Card(
        modifier = Modifier.padding(horizontal = 16.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        ListItem(
            modifier = Modifier.clickable { /* open detail screen */ },
            leadingContent = {
                AsyncImage(
                    model = NetworkService.profileImageUrl(userProfile?.profileImageUrl),
                    contentDescription = "Profile picture",
                    contentScale = ContentScale.Crop,
                    modifier  = Modifier
                        .size(45.dp)
                        .clip(CircleShape)
                )
            },

            headlineContent = { Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,

                ){

                Text(
                    userName,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.weight(1f))
                Text("Rating: 1018",color = MaterialTheme.colorScheme.onSurfaceVariant,)

            } },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
        )

        HorizontalDivider(
            thickness = 2.dp,
            color = MaterialTheme.colorScheme.surfaceContainer
        )
        ListItem(
            modifier = Modifier.clickable { /* open detail screen */ },
            /*leadingContent = {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFFD9D9D9), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Person,
                            contentDescription = null,
                            tint = Color(0xFFFFFFFF),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },*/

            headlineContent = { Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
            ){
                Icon(
                    ImageVector.vectorResource(id = R.drawable.add_circle),
                    contentDescription = null,
                    modifier = Modifier
                        .size(20.dp)
                )
                Text(
                    "Add Player",
                    fontWeight = FontWeight.Bold
                )
            } },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
        )



    }

}

@Composable
private fun Team2Header(){
    Row(
        modifier = Modifier
            .padding(horizontal = 30.dp)
            .padding(bottom = 10.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,

        ){
        Text(
            "Team 2",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.weight(1f))
        Text(
            "335",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun Team2() {
    Card(
        modifier = Modifier.padding(horizontal = 16.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        ListItem(
            modifier = Modifier.clickable { /* open detail screen */ },
            /*leadingContent = {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFFD9D9D9), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = null,
                        tint = Color(0xFFFFFFFF),
                        modifier = Modifier.size(22.dp)
                    )
                }
            },*/

            headlineContent = { Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
            ){
                Icon(
                    ImageVector.vectorResource(id = R.drawable.add_circle),
                    contentDescription = null,
                    modifier = Modifier
                        .size(20.dp)
                )
                Text(
                    "Add Player",
                    fontWeight = FontWeight.Bold
                )

            } },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
        )

        HorizontalDivider(
            thickness = 2.dp,
            color = MaterialTheme.colorScheme.surfaceContainer
        )
        ListItem(
            modifier = Modifier.clickable { /* open detail screen */ },
            /*leadingContent = {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFFD9D9D9), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Person,
                            contentDescription = null,
                            tint = Color(0xFFFFFFFF),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },*/

            headlineContent = { Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
            ){
                Icon(
                    ImageVector.vectorResource(id = R.drawable.add_circle),
                    contentDescription = null,
                    modifier = Modifier
                        .size(20.dp)
                )
                Text(
                    "Add Player",
                    fontWeight = FontWeight.Bold
                )
            } },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
        )



    }

}