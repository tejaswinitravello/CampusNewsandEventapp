package app.campusnewsevents.tejaswinis3567095.manageapp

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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import app.campusnewsevents.tejaswinis3567095.CampusNewsItem
import coil.compose.AsyncImage

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

val NewsScreenBackground = Color(0xFFF7F8F4)
val NewsScreenInk = Color(0xFF1E2A24)
private val NewsScreenMuted = Color(0xFF778078)
private val NewsScreenGreen = Color(0xFF28634C)

@Composable
fun CampusNewsScreen(
    onBack: () -> Unit,
    onNewsClick: (String) -> Unit,
    onUploadClick: () -> Unit

) {
    var news by remember { mutableStateOf(emptyList<CampusNewsItem>()) }
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val newsRef = FirebaseDatabase.getInstance()
            .getReference("newsByUser")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                news = snapshot.children.flatMap { userSnapshot ->
                    val userKey = userSnapshot.key ?: return@flatMap emptyList()

                    userSnapshot.children.mapNotNull { postSnapshot ->
                        val postId = postSnapshot.key ?: return@mapNotNull null
                        val title = postSnapshot.child("title")
                            .getValue(String::class.java)
                            ?: return@mapNotNull null

                        CampusNewsItem(
                            id = "$userKey/$postId",
                            title = title,
                            category = postSnapshot.child("category")
                                .getValue(String::class.java).orEmpty(),
                            summary = postSnapshot.child("summary")
                                .getValue(String::class.java).orEmpty(),
                            imageUrl = postSnapshot.child("imageUrl")
                                .getValue(String::class.java),
                            publishedAt = postSnapshot.child("publishedAt")
                                .getValue(String::class.java).orEmpty()
                        )
                    }
                }.sortedByDescending { it.publishedAt }

                isLoading = false
                errorMessage = null
            }

            override fun onCancelled(error: DatabaseError) {
                isLoading = false
                errorMessage = error.message
            }
        }

        newsRef.addValueEventListener(listener)

        onDispose {
            newsRef.removeEventListener(listener)
        }
    }

    val categories = listOf("All") + news
        .map { it.category }
        .filter { it.isNotBlank() }
        .distinct()
        .sorted()

    val filteredNews = news.filter { article ->
        val matchesCategory =
            selectedCategory == "All" || article.category == selectedCategory

        val matchesQuery =
            query.isBlank() ||
                    article.title.contains(query, ignoreCase = true) ||
                    article.summary.contains(query, ignoreCase = true) ||
                    article.category.contains(query, ignoreCase = true)

        matchesCategory && matchesQuery
    }

    Surface(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
        color = NewsScreenBackground
    ) {
        Box(modifier = Modifier.fillMaxSize()) {

            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "←",
                        modifier = Modifier
                            .clickable(onClick = onBack)
                            .padding(end = 16.dp),
                        color = NewsScreenInk,
                        fontSize = 25.sp
                    )

                    Column {
                        Text(
                            text = "Campus news",
                            color = NewsScreenInk,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "News and announcements from your college",
                            color = NewsScreenMuted,
                            fontSize = 12.sp
                        )
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    placeholder = { Text("Search campus news") },
                    leadingIcon = { Text("⌕", fontSize = 21.sp) }
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category) }
                        )
                    }
                }

                when {
                    isLoading -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = NewsScreenGreen)
                    }

                    errorMessage != null -> NewsMessage(
                        title = "Couldn’t load news",
                        message = errorMessage.orEmpty()
                    )

                    filteredNews.isEmpty() -> NewsMessage(
                        title = "No articles found",
                        message = "Try another search or choose a different category."
                    )

                    else -> LazyColumn(
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 4.dp,
                            bottom = 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredNews, key = { it.id }) { article ->
                            CampusNewsArticleCard(
                                article = article,
                                onClick = { onNewsClick(article.id) }
                            )
                        }
                    }
                }
            }

            ExtendedFloatingActionButton(
                onClick = onUploadClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp),
                containerColor = EventPageGreen,
                contentColor = Color.White,
                text = { Text("Add News") },
                icon = { Text("+", fontSize = 22.sp) }
            )
        }
    }
}

@Composable
private fun CampusNewsArticleCard(
    article: CampusNewsItem,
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
        if (!article.imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = article.imageUrl,
                contentDescription = article.title,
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
                text = article.category.ifBlank { "Campus news" }.uppercase(),
                color = NewsScreenGreen,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = article.title,
                color = NewsScreenInk,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 5.dp)
            )

            Text(
                text = article.summary,
                color = NewsScreenMuted,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 5.dp)
            )

            Text(
                text = article.publishedAt,
                color = NewsScreenMuted,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 7.dp)
            )
        }

        Text("›", color = NewsScreenMuted, fontSize = 24.sp)
    }
}

@Composable
private fun NewsMessage(
    title: String,
    message: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            color = NewsScreenInk,
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = message,
            color = NewsScreenMuted,
            fontSize = 13.sp
        )
    }
}