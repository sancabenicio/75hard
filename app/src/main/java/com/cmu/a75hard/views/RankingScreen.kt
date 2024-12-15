package com.cmu.a75hard.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberImagePainter
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.cmu.a75hard.R

data class UserDetails(val position: Int, val name: String, val points: Int, val profileImageUrl: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankingScreen(navController: NavController) {
    val rankingScreenTitle = stringResource(R.string.ranking_screen_title)
    val backStr = stringResource(R.string.back)
    val positionLabel = stringResource(R.string.position_label)
    val nameLabel = stringResource(R.string.name_label)
    val pointsLabel = stringResource(R.string.points_label)
    val topRankTrophyDescription = stringResource(R.string.top_rank_trophy_description)

    val rankingData = listOf(
        UserDetails(1, "John", 979, "https://example.com/profile1.jpg"),
        UserDetails(2, "Mike", 756, "https://example.com/profile2.jpg"),
        UserDetails(3, "Kayla", 678, "https://example.com/profile3.jpg"),
        UserDetails(4, "Walter", 465, "https://example.com/profile4.jpg"),
        UserDetails(5, "Britney", 315, "https://example.com/profile5.jpg"),
        UserDetails(6, "Kevin", 156, "https://example.com/profile6.jpg"),
        UserDetails(7, "Kayla", 678, "https://example.com/profile7.jpg"),
        UserDetails(8, "Walter", 465, "https://example.com/profile8.jpg"),
        UserDetails(9, "Britney", 315, "https://example.com/profile9.jpg"),
        UserDetails(10, "Kevin", 156, "https://example.com/profile10.jpg"),
        UserDetails(11, "Mike", 756, "https://example.com/profile11.jpg"),
        UserDetails(12, "Kayla", 678, "https://example.com/profile12.jpg"),
        UserDetails(13, "Walter", 465, "https://example.com/profile13.jpg"),
        UserDetails(14, "Britney", 315, "https://example.com/profile14.jpg"),
        UserDetails(15, "Kevin", 156, "https://example.com/profile15.jpg"),
        UserDetails(16, "Kevin", 156, "https://example.com/profile16.jpg")
    )

    var selectedUser by remember { mutableStateOf<UserDetails?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = rankingScreenTitle, fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_back),
                            contentDescription = backStr
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        content = { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = positionLabel,
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onPrimary,
                        textAlign = TextAlign.Start
                    )
                    Text(
                        text = nameLabel,
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = pointsLabel,
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End
                    )
                }

                // Data Rows
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(rankingData) { user ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clickable { selectedUser = user },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = user.position.toString(),
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Start
                            )
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = user.name,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    textAlign = TextAlign.Center
                                )
                                if (user.position == 1) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_trophy),
                                        contentDescription = topRankTrophyDescription,
                                        modifier = Modifier
                                            .size(30.dp)
                                            .padding(start = 4.dp),
                                        tint = Color(0xFFFFD700)
                                    )
                                }
                            }
                            Text(
                                text = user.points.toString(),
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }

            if (selectedUser != null) {
                UserDetailsDialog(user = selectedUser!!, onDismiss = { selectedUser = null })
            }
        }
    )
}

@Composable
fun UserDetailsDialog(user: UserDetails, onDismiss: () -> Unit) {
    val profilePictureDescription = stringResource(R.string.profile_picture_description)
    val positionDynamicStr = stringResource(R.string.position_dynamic, user.position)
    val pointsDynamicStr = stringResource(R.string.points_dynamic, user.points)
    val moreRelevantDataStr = stringResource(R.string.more_relevant_data)
    val closeStr = stringResource(R.string.close)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = rememberImagePainter(user.profileImageUrl),
                    contentDescription = profilePictureDescription,
                    modifier = Modifier
                        .size(48.dp)
                        .padding(end = 8.dp)
                )
                Text(
                    text = user.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        },
        text = {
            Column {
                Text(text = positionDynamicStr, color = MaterialTheme.colorScheme.onBackground)
                Text(text = pointsDynamicStr, color = MaterialTheme.colorScheme.onBackground)
                Text(text = moreRelevantDataStr, color = MaterialTheme.colorScheme.onBackground)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(closeStr, color = MaterialTheme.colorScheme.primary)
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        tonalElevation = 8.dp
    )
}
