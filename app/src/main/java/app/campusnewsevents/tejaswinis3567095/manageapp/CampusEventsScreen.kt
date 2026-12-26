package app.campusnewsevents.tejaswinis3567095.manageapp

import android.util.Base64
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener

data class CampusEvent(
    val path: String,
    val title: String,
    val dateLabel: String,
    val dateTime: String,
    val time: String,
    val venue: String,
    val organizer: String,
    val imageUrl: String,
    val description: String,
    val postedByEmail: String
)

val EventPageBackground = Color(0xFFF7F8F4)
val EventPageInk = Color(0xFF1E2A24)
val EventPageMuted = Color(0xFF778078)
val EventPageGreen = Color(0xFF28634C)

fun attendeeEmailKey(email: String): String =
    Base64.encodeToString(
        email.trim().lowercase().toByteArray(Charsets.UTF_8),
        Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
    )

@Composable
fun CampusEventsScreen(
    onBack: () -> Unit,
    onEventClick: (String) -> Unit,
    onUploadClick: () -> Unit
) {
    var events by remember { mutableStateOf(emptyList<CampusEvent>()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val eventsRef = FirebaseDatabase.getInstance()
            .getReference("eventsByUser")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                events = snapshot.children.flatMap { userSnapshot ->
                    val posterKey = userSnapshot.key ?: return@flatMap emptyList()

                    userSnapshot.children.mapNotNull { eventSnapshot ->
                        val eventId = eventSnapshot.key ?: return@mapNotNull null
                        val title = eventSnapshot.child("title")
                            .getValue(String::class.java)
                            ?: return@mapNotNull null

                        CampusEvent(
                            path = "$posterKey/$eventId",
                            title = title,
                            dateLabel = eventSnapshot.child("dateLabel")
                                .getValue(String::class.java).orEmpty(),
                            dateTime = eventSnapshot.child("dateTime")
                                .getValue(String::class.java).orEmpty(),
                            time = eventSnapshot.child("time")
                                .getValue(String::class.java).orEmpty(),
                            venue = eventSnapshot.child("venue")
                                .getValue(String::class.java).orEmpty(),
                            organizer = eventSnapshot.child("organizer")
                                .getValue(String::class.java).orEmpty(),
                            imageUrl = eventSnapshot.child("imageUrl")
                                .getValue(String::class.java).orEmpty(),
                            description = eventSnapshot.child("description")
                                .getValue(String::class.java).orEmpty(),
                            postedByEmail = eventSnapshot.child("postedByEmail")
                                .getValue(String::class.java).orEmpty()
                        )
                    }
                }.sortedBy { it.dateTime }

                isLoading = false
                errorMessage = null
            }

            override fun onCancelled(error: DatabaseError) {
                isLoading = false
                errorMessage = error.message
            }
        }

        eventsRef.addValueEventListener(listener)

        onDispose {
            eventsRef.removeEventListener(listener)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
        color = EventPageBackground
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
                        color = EventPageInk,
                        fontSize = 25.sp
                    )
                    Column {
                        Text(
                            text = "Campus events",
                            color = EventPageInk,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Find something happening on campus",
                            color = EventPageMuted,
                            fontSize = 12.sp
                        )
                    }
                }

                when {
                    isLoading -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = EventPageGreen)
                    }

                    errorMessage != null -> EventEmptyState(
                        title = "Couldn’t load events",
                        message = errorMessage.orEmpty()
                    )

                    events.isEmpty() -> EventEmptyState(
                        title = "No upcoming events",
                        message = "Check back soon for new campus events."
                    )

                    else -> LazyColumn(
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 4.dp,
                            bottom = 100.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(events, key = { it.path }) { event ->
                            CampusEventListCard(
                                event = event,
                                onClick = { onEventClick(event.path) }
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
                text = { Text("Add event") },
                icon = { Text("+", fontSize = 22.sp) }
            )
        }
    }
}

@Composable
private fun CampusEventListCard(
    event: CampusEvent,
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
        if (event.imageUrl.isNotBlank()) {
            AsyncImage(
                model = event.imageUrl,
                contentDescription = event.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 98.dp, height = 112.dp)
                    .clip(RoundedCornerShape(13.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(width = 98.dp, height = 112.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Color(0xFFDCE9DF)),
                contentAlignment = Alignment.Center
            ) {
                Text("📅", fontSize = 30.sp)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 13.dp, end = 4.dp)
        ) {
            Text(
                text = event.dateLabel.ifBlank { "Upcoming" }.uppercase(),
                color = EventPageGreen,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = event.title,
                color = EventPageInk,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 5.dp)
            )
            Text(
                text = "◷  ${event.time}",
                color = EventPageMuted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = "⌖  ${event.venue}",
                color = EventPageMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "View details  →",
                color = EventPageGreen,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}


@Composable
fun EventEmptyState(
    title: String,
    message: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            title,
            color = EventPageInk,
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(8.dp))
        Text(
            message,
            color = EventPageMuted,
            fontSize = 13.sp
        )
    }
}