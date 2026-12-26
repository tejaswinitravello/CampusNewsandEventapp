package app.campusnewsevents.tejaswinis3567095.manageapp

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

private data class FullCampusArticle(
    val title: String = "",
    val category: String = "",
    val summary: String = "",
    val body: String = "",
    val imageUrl: String = "",
    val publishedAt: String = "",
    val postedByEmail: String = ""
)

private val ArticlePageBackground = Color(0xFFF7F8F4)
private val ArticlePageInk = Color(0xFF1E2A24)
private val ArticlePageMuted = Color(0xFF778078)
private val ArticlePageGreen = Color(0xFF28634C)

private const val ARTICLE_PREFS = "campus_local_storage"
private const val FAVORITE_ARTICLE_PATHS = "favorite_article_paths"

private fun isArticleFavorite(context: Context, articlePath: String): Boolean {
    val savedPaths = context
        .getSharedPreferences(ARTICLE_PREFS, Context.MODE_PRIVATE)
        .getStringSet(FAVORITE_ARTICLE_PATHS, emptySet())
        .orEmpty()

    return articlePath in savedPaths
}

private fun toggleArticleFavorite(context: Context, articlePath: String): Boolean {
    val preferences =
        context.getSharedPreferences(ARTICLE_PREFS, Context.MODE_PRIVATE)

    // Copy the set before changing it; SharedPreferences may return a backed set.
    val savedPaths = preferences
        .getStringSet(FAVORITE_ARTICLE_PATHS, emptySet())
        .orEmpty()
        .toMutableSet()

    val isNowFavorite = if (articlePath in savedPaths) {
        savedPaths.remove(articlePath)
        false
    } else {
        savedPaths.add(articlePath)
        true
    }

    preferences.edit()
        .putStringSet(FAVORITE_ARTICLE_PATHS, savedPaths)
        .apply()

    return isNowFavorite
}

@Composable
fun CampusNewsArticleScreen(
    articlePath: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var article by remember(articlePath) {
        mutableStateOf<FullCampusArticle?>(null)
    }
    var isLoading by remember(articlePath) {
        mutableStateOf(true)
    }
    var errorMessage by remember(articlePath) {
        mutableStateOf<String?>(null)
    }
    var isFavorite by remember(articlePath) {
        mutableStateOf(isArticleFavorite(context, articlePath))
    }

    DisposableEffect(articlePath) {
        val pathParts = articlePath.split("/")

        if (pathParts.size != 2 || pathParts.any { it.isBlank() }) {
            isLoading = false
            errorMessage = "This article reference is invalid."
            onDispose { }
        } else {
            val articleRef = FirebaseDatabase.getInstance()
                .getReference("newsByUser")
                .child(pathParts[0])
                .child(pathParts[1])

            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (!snapshot.exists()) {
                        article = null
                        errorMessage = "This article is no longer available."
                    } else {
                        article = FullCampusArticle(
                            title = snapshot.child("title")
                                .getValue(String::class.java).orEmpty(),
                            category = snapshot.child("category")
                                .getValue(String::class.java).orEmpty(),
                            summary = snapshot.child("summary")
                                .getValue(String::class.java).orEmpty(),
                            body = snapshot.child("body")
                                .getValue(String::class.java).orEmpty(),
                            imageUrl = snapshot.child("imageUrl")
                                .getValue(String::class.java).orEmpty(),
                            publishedAt = snapshot.child("publishedAt")
                                .getValue(String::class.java).orEmpty(),
                            postedByEmail = snapshot.child("postedByEmail")
                                .getValue(String::class.java).orEmpty()
                        )
                        errorMessage = null
                    }
                    isLoading = false
                }

                override fun onCancelled(error: DatabaseError) {
                    isLoading = false
                    errorMessage = error.message
                }
            }

            articleRef.addValueEventListener(listener)

            onDispose {
                articleRef.removeEventListener(listener)
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
        color = ArticlePageBackground
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            when {
                isLoading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ArticlePageGreen)
                }

                errorMessage != null -> Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        color = ArticlePageInk,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Go back",
                        color = ArticlePageGreen,
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .clickable(onClick = onBack)
                            .padding(8.dp)
                    )
                }

                article != null -> {
                    val loadedArticle = article!!

                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(290.dp)
                        ) {
                            if (loadedArticle.imageUrl.isNotBlank()) {
                                AsyncImage(
                                    model = loadedArticle.imageUrl,
                                    contentDescription = loadedArticle.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFFDCE9DF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("📰", fontSize = 58.sp)
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 18.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                ArticleRoundButton(
                                    label = "‹",
                                    onClick = onBack
                                )

                                ArticleRoundButton(
                                    label = if (isFavorite) "♥" else "♡",
                                    onClick = {
                                        isFavorite = toggleArticleFavorite(
                                            context = context,
                                            articlePath = articlePath
                                        )
                                    }
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 22.dp)
                        ) {
                            Text(
                                text = loadedArticle.category
                                    .ifBlank { "Campus news" }
                                    .uppercase(),
                                color = ArticlePageGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                modifier = Modifier.padding(top = 24.dp)
                            )

                            Text(
                                text = loadedArticle.title,
                                color = ArticlePageInk,
                                fontSize = 28.sp,
                                lineHeight = 35.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 9.dp)
                            )

                            Row(
                                modifier = Modifier.padding(top = 15.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("◷", color = ArticlePageGreen, fontSize = 15.sp)
                                Text(
                                    text = loadedArticle.publishedAt.ifBlank {
                                        "Campus update"
                                    },
                                    color = ArticlePageMuted,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(start = 7.dp)
                                )
                            }

                            if (loadedArticle.postedByEmail.isNotBlank()) {
                                Text(
                                    text = "Posted by ${loadedArticle.postedByEmail}",
                                    color = ArticlePageMuted,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(top = 7.dp)
                                )
                            }

                            if (loadedArticle.summary.isNotBlank()) {
                                Text(
                                    text = loadedArticle.summary,
                                    color = ArticlePageInk,
                                    fontSize = 17.sp,
                                    lineHeight = 26.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(top = 24.dp)
                                )
                            }

                            Spacer(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 22.dp)
                                    .height(1.dp)
                                    .background(Color(0xFFE3E8E1))
                            )

                            Text(
                                text = loadedArticle.body.ifBlank {
                                    loadedArticle.summary
                                },
                                color = Color(0xFF39463E),
                                fontSize = 15.sp,
                                lineHeight = 25.sp,
                                modifier = Modifier.padding(top = 20.dp, bottom = 32.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArticleRoundButton(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.94f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = ArticlePageInk,
            fontSize = 25.sp,
            fontWeight = FontWeight.Medium
        )
    }
}