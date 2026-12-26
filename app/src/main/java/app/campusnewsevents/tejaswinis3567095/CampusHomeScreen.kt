package app.campusnewsevents.tejaswinis3567095

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

data class CampusNewsItem(
    val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val imageUrl: String? = null,
    val publishedAt: String
)

data class CampusEventItem(
    val id: String,
    val title: String,
    val dateLabel: String,
    val time: String,
    val venue: String,
    val organizer: String,
    val imageUrl: String? = null
)

private val CampusBackground = Color(0xFFF7F8F4)
private val CampusInk = Color(0xFF1E2A24)
private val CampusMuted = Color(0xFF778078)
private val CampusGreen = Color(0xFF28634C)
private val CampusLine = Color(0xFFE7EBE5)

@Composable
fun CampusHomeFirebaseScreen(
    studentName: String,
    onSearchClick: () -> Unit,
    onNewsClick: (String) -> Unit,
    onEventsClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onProfileClick: () -> Unit,
    onRegisterClick: (String) -> Unit
) {
    var news by remember { mutableStateOf(emptyList<CampusNewsItem>()) }
    var events by remember { mutableStateOf(emptyList<CampusEventItem>()) }

    DisposableEffect(Unit) {
        val database = FirebaseDatabase.getInstance()

        val newsRef = database.getReference("newsByUser")
        val eventsRef = database.getReference("eventsByUser")

        val newsListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                news = snapshot.children
                    .flatMap { userSnapshot ->
                        val userKey = userSnapshot.key ?: return@flatMap emptyList()

                        userSnapshot.children.mapNotNull { post ->
                            val postId = post.key ?: return@mapNotNull null

                            val title = post.child("title")
                                .getValue(String::class.java)
                                ?: return@mapNotNull null

                            CampusNewsItem(
                                id = "$userKey/$postId",
                                title = title,
                                category = post.child("category")
                                    .getValue(String::class.java).orEmpty(),
                                summary = post.child("summary")
                                    .getValue(String::class.java).orEmpty(),
                                imageUrl = post.child("imageUrl")
                                    .getValue(String::class.java),
                                publishedAt = post.child("publishedAt")
                                    .getValue(String::class.java).orEmpty()
                            )
                        }
                    }
                    .sortedByDescending { it.publishedAt }
            }

            override fun onCancelled(error: DatabaseError) {
                // Add logging or error UI here if needed.
            }
        }

        val eventsListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                events = snapshot.children
                    .flatMap { userSnapshot ->
                        val posterKey = userSnapshot.key ?: return@flatMap emptyList()


                        userSnapshot.children.mapNotNull { post ->
                            val eventId = post.key ?: return@mapNotNull null

                            val title = post.child("title")
                                .getValue(String::class.java)
                                ?: return@mapNotNull null

                            CampusEventItem(
                                id = "$posterKey/$eventId",
                                title = title,
                                dateLabel = post.child("dateLabel")
                                    .getValue(String::class.java).orEmpty(),
                                time = post.child("time")
                                    .getValue(String::class.java).orEmpty(),
                                venue = post.child("venue")
                                    .getValue(String::class.java).orEmpty(),
                                organizer = post.child("organizer")
                                    .getValue(String::class.java).orEmpty(),
                                imageUrl = post.child("imageUrl")
                                    .getValue(String::class.java)
                            )
                        }
                    }
            }

            override fun onCancelled(error: DatabaseError) {
                // Add logging or error UI here if needed.
            }
        }

        newsRef.addValueEventListener(newsListener)
        eventsRef.addValueEventListener(eventsListener)

        onDispose {
            newsRef.removeEventListener(newsListener)
            eventsRef.removeEventListener(eventsListener)
        }
    }

    CampusHomeScreen(
        studentName = studentName,
        news = news,
        events = events,
        onSearchClick = onSearchClick,
        onNewsClick = onNewsClick,
        onEventsClick = onEventsClick,
        onCalendarClick = onCalendarClick,
        onProfileClick = onProfileClick,
        onRegisterClick = onRegisterClick
    )
}

@Composable
fun CampusHomeScreen(
    studentName: String,
    news: List<CampusNewsItem>,
    events: List<CampusEventItem>,
    onSearchClick: () -> Unit,
    onNewsClick: (String) -> Unit,
    onEventsClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onProfileClick: () -> Unit,
    onRegisterClick: (String) -> Unit
) {

    var selectedCategory by remember { mutableStateOf("All") }

    val filteredNews = if (selectedCategory == "All") {
        news
    } else {
        news.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        color = CampusBackground
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                item {
                    CampusHeader(
                        studentName = studentName,
                        onProfileClick = onProfileClick
                    )
                }

                item {
                    SearchBar(onClick = onSearchClick)
                }

                item {
                    SectionHeading(
                        title = "Your campus, up to date",
                        subtitle = "The latest from around college"
                    )
                }

                item {
                    CategoryRow(
                        categories = listOf(
                            "All",
                            "Announcements",
                            "Campus life",
                            "Academics",
                            "Sports"
                        ),
                        selectedCategory = selectedCategory,
                        onCategorySelected = { selectedCategory = it }
                    )
                }

                item {
                    val latestNews = filteredNews.take(3)

                    if (latestNews.isEmpty()) {
                        EmptySectionMessage(
                            if (selectedCategory == "All") {
                                "No campus news yet"
                            } else {
                                "No news in $selectedCategory yet"
                            }
                        )
                    } else {
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            latestNews.forEach { item ->
                                NewsCard(
                                    news = item,
                                    onClick = { onNewsClick(item.id) }
                                )
                            }
                        }
                    }
                }

                item {
                    SectionHeading(
                        title = "Coming up",
                        subtitle = "Make plans for campus",
                        actionLabel = "See all",
                        onActionClick = onEventsClick
                    )
                }

                item {
                    if (events.isEmpty()) {
                        EmptySectionMessage("No upcoming events")
                    } else {
                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(start = 20.dp, end = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            events.take(5).forEach { event ->
                                EventCard(
                                    event = event,
                                    onClick = { onRegisterClick(event.id) }
                                )
                            }
                        }
                    }
                }
            }

            CampusBottomNavigation(
                selected = "Home",
                onHomeClick = {},
                onNewsClick = onSearchClick,
                onCalendarClick = onCalendarClick,
                onProfileClick = onProfileClick
            )
        }
    }
}

@Composable
private fun CampusHeader(
    studentName: String,
    onProfileClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "CAMPUS CONNECT",
                color = CampusGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = "Good morning, $studentName",
                color = CampusInk,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Here’s what’s happening today",
                color = CampusMuted,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 3.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color(0xFFDCE9DF))
                .clickable(onClick = onProfileClick),
            contentAlignment = Alignment.Center
        ) {
            Text("👤", fontSize = 20.sp)
        }
    }
}

@Composable
private fun SearchBar(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("⌕", color = CampusMuted, fontSize = 22.sp)
        Text(
            text = "Search news, events, and more",
            color = CampusMuted,
            fontSize = 14.sp,
            modifier = Modifier.padding(start = 10.dp)
        )
    }
}

@Composable
private fun SectionHeading(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = CampusInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(
                subtitle,
                color = CampusMuted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 3.dp)
            )
        }

        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                color = CampusGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(8.dp)
            )
        }
    }
}

@Composable
private fun CategoryRow(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 8.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEach { category ->
            val selected = category.equals(selectedCategory, ignoreCase = true)

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (selected) CampusGreen else Color.White)
                    .clickable { onCategorySelected(category) }
                    .padding(horizontal = 15.dp, vertical = 9.dp)
            ) {
                Text(
                    text = category,
                    color = if (selected) Color.White else CampusMuted,
                    fontSize = 12.sp,
                    fontWeight = if (selected) {
                        FontWeight.SemiBold
                    } else {
                        FontWeight.Normal
                    }
                )
            }
        }
    }
}


@Composable
private fun NewsCard(
    news: CampusNewsItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {


        if (!news.imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = news.imageUrl,
                contentDescription = news.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 96.dp, height = 102.dp)
                    .clip(RoundedCornerShape(13.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(width = 96.dp, height = 102.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Color(0xFFE4EEE6)),
                contentAlignment = Alignment.Center
            ) {
                Text("📰", fontSize = 30.sp)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 13.dp, end = 4.dp)
        ) {
            Text(
                news.category.uppercase(),
                color = CampusGreen,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp
            )
            Text(
                news.title,
                color = CampusInk,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 5.dp)
            )
            Text(
                news.summary,
                color = CampusMuted,
                fontSize = 11.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                news.publishedAt,
                color = CampusMuted,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        Text("›", color = CampusMuted, fontSize = 24.sp)
    }
}



@Composable
private fun EventCard(
    event: CampusEventItem,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(250.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .background(Color(0xFFDCE9DF))
        ) {
            if (!event.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = event.imageUrl,
                    contentDescription = event.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = "📅",
                    modifier = Modifier.align(Alignment.Center),
                    fontSize = 36.sp
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color.White)
                    .padding(horizontal = 11.dp, vertical = 7.dp)
            ) {
                Text(
                    text = event.dateLabel,
                    color = CampusGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = event.title,
                color = CampusInk,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "◷  ${event.time}",
                color = CampusMuted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = "⌖  ${event.venue}",
                color = CampusMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Register for event  →",
                color = CampusGreen,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}

@Composable
private fun EventCardOld(
    event: CampusEventItem,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(250.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .background(Color(0xFFDCE9DF))
                .padding(14.dp),
            contentAlignment = Alignment.TopStart
        ) {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color.White)
                    .padding(horizontal = 11.dp, vertical = 7.dp)
            ) {
                Text(
                    event.dateLabel,
                    color = CampusGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                event.title,
                color = CampusInk,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "◷  ${event.time}",
                color = CampusMuted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                "⌖  ${event.venue}",
                color = CampusMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                "Register for event  →",
                color = CampusGreen,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}

@Composable
private fun EmptySectionMessage(message: String) {
    Text(
        text = message,
        color = CampusMuted,
        fontSize = 13.sp,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
    )
}

@Composable
private fun CampusBottomNavigation(
    selected: String,
    onHomeClick: () -> Unit,
    onNewsClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    NavigationBar(containerColor = Color.White) {
        NavigationBarItem(
            selected = selected == "Home",
            onClick = onHomeClick,
            icon = { Text("\uD83C\uDFE0") },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = selected == "News",
            onClick = onNewsClick,
            icon = { Text("\uD83D\uDCF0") },
            label = { Text("News") }
        )
        NavigationBarItem(
            selected = selected == "Calendar",
            onClick = onCalendarClick,
            icon = { Text("\uD83D\uDDD3\uFE0F") },
            label = { Text("My Posts") }
        )
        NavigationBarItem(
            selected = selected == "Profile",
            onClick = onProfileClick,
            icon = { Text("👤") },
            label = { Text("Profile") }
        )
    }
}