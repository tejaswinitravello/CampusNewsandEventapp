package app.campusnewsevents.tejaswinis3567095.manageapp

import android.util.Base64
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.campusnewsevents.tejaswinis3567095.AppUserData
import coil.compose.AsyncImage
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

private fun managementEmailKey(email: String): String =
    Base64.encodeToString(
        email.trim().lowercase().toByteArray(Charsets.UTF_8),
        Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
    )

private data class ManagedNews(
    val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val imageUrl:String
)

private data class ManagedEvent(
    val id: String,
    val title: String,
    val dateLabel: String,
    val time: String,
    val venue: String,
    val imageUrl:String
)

private data class EventAttendee(
    val id: String,
    val name: String,
    val email: String,
    val course: String
)

private val ManageInk = Color(0xFF1E2A24)
private val ManageMuted = Color(0xFF778078)
private val ManageGreen = Color(0xFF28634C)
private val ManageBackground = Color(0xFFF7F8F4)

@Composable
fun MyCampusPostsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val email = AppUserData.getUserEmail(context).orEmpty()
    val ownerKey = remember(email) { managementEmailKey(email) }

    var selectedTab by remember { mutableStateOf(0) }
    var news by remember { mutableStateOf(emptyList<ManagedNews>()) }
    var events by remember { mutableStateOf(emptyList<ManagedEvent>()) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var actionError by remember { mutableStateOf<String?>(null) }
    var deleteTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var selectedEventForAttendees by remember { mutableStateOf<ManagedEvent?>(null) }

    DisposableEffect(ownerKey) {
        if (email.isBlank()) {
            isLoading = false
            loadError = "Sign in to view your posts."
            onDispose { }
        } else {
            val database = FirebaseDatabase.getInstance()
            val newsRef = database.getReference("newsByUser").child(ownerKey)
            val eventsRef = database.getReference("eventsByUser").child(ownerKey)

            val newsListener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    news = snapshot.children.mapNotNull { item ->
                        val id = item.key ?: return@mapNotNull null
                        val title = item.child("title")
                            .getValue(String::class.java) ?: return@mapNotNull null

                        ManagedNews(
                            id = id,
                            title = title,
                            category = item.child("category")
                                .getValue(String::class.java).orEmpty(),
                            summary = item.child("summary")
                                .getValue(String::class.java).orEmpty(),
                            imageUrl = item.child("imageUrl")
                                .getValue(String::class.java).orEmpty()
                        )
                    }
                    isLoading = false
                }

                override fun onCancelled(error: DatabaseError) {
                    isLoading = false
                    loadError = error.message
                }
            }

            val eventsListener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    events = snapshot.children.mapNotNull { item ->
                        val id = item.key ?: return@mapNotNull null
                        val title = item.child("title")
                            .getValue(String::class.java) ?: return@mapNotNull null

                        ManagedEvent(
                            id = id,
                            title = title,
                            dateLabel = item.child("dateLabel")
                                .getValue(String::class.java).orEmpty(),
                            time = item.child("time")
                                .getValue(String::class.java).orEmpty(),
                            venue = item.child("venue")
                                .getValue(String::class.java).orEmpty(),
                            imageUrl = item.child("imageUrl")
                                .getValue(String::class.java).orEmpty()
                        )
                    }
                    isLoading = false
                }

                override fun onCancelled(error: DatabaseError) {
                    isLoading = false
                    loadError = error.message
                }
            }

            newsRef.addValueEventListener(newsListener)
            eventsRef.addValueEventListener(eventsListener)

            onDispose {
                newsRef.removeEventListener(newsListener)
                eventsRef.removeEventListener(eventsListener)
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
        color = ManageBackground
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text("← Back", color = ManageGreen)
                }
                Text(
                    text = "My posts",
                    color = ManageInk,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("News (${news.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Events (${events.size})") }
                )
            }

            when {
                isLoading -> Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = ManageGreen)
                }

                loadError != null -> ManageEmptyState(
                    title = "Couldn’t load your posts",
                    message = loadError.orEmpty()
                )

                selectedTab == 0 && news.isEmpty() -> ManageEmptyState(
                    title = "No news posts yet",
                    message = "News you publish will appear here."
                )

                selectedTab == 1 && events.isEmpty() -> ManageEmptyState(
                    title = "No events posted yet",
                    message = "Events you publish will appear here."
                )

                selectedTab == 0 -> LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(news, key = { it.id }) { item ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(Modifier
                                .fillMaxWidth()
                                .padding(16.dp)) {
                                Text(
                                    item.category.ifBlank { "Campus news" },
                                    color = ManageGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                if (item.imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = item.imageUrl,
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().height(150.dp)
                                    )
                                }

                                Text(
                                    item.title,
                                    color = ManageInk,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 5.dp)
                                )
                                if (item.summary.isNotBlank()) {
                                    Text(
                                        item.summary,
                                        color = ManageMuted,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(top = 5.dp)
                                    )
                                }
                                TextButton(
                                    onClick = { deleteTarget = "news" to item.id },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("Delete news", color = Color(0xFFB3261E))
                                }
                            }
                        }
                    }
                }

                else -> LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(events, key = { it.id }) { item ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                if (item.imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = item.imageUrl,
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().height(150.dp)
                                    )
                                }
                                Text(
                                    item.title,
                                    color = ManageInk,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    listOf(item.dateLabel, item.time)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" · "),
                                    color = ManageGreen,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(top = 5.dp)
                                )
                                if (item.venue.isNotBlank()) {
                                    Text(
                                        item.venue,
                                        color = ManageMuted,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            selectedEventForAttendees = item
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Registrations")
                                    }

                                    TextButton(
                                        onClick = { deleteTarget = "event" to item.id },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Delete", color = Color(0xFFB3261E))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (actionError != null) {
                Text(
                    text = actionError.orEmpty(),
                    color = Color(0xFFB3261E),
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }

    deleteTarget?.let { (type, id) ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(if (type == "news") "Delete news?" else "Delete event?") },
            text = {
                Text(
                    if (type == "news") {
                        "This news post will be removed."
                    } else {
                        "This event and its registration records will be removed."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val database = FirebaseDatabase.getInstance()
                        val task = if (type == "news") {
                            database.getReference("newsByUser")
                                .child(ownerKey)
                                .child(id)
                                .removeValue()
                        } else {
                            val updates = mapOf<String, Any?>(
                                "/eventsByUser/$ownerKey/$id" to null,
                                "/eventRegistrations/$ownerKey/$id" to null
                            )
                            database.reference.updateChildren(updates)
                        }

                        task.addOnFailureListener { error ->
                            actionError = error.message ?: "Delete failed."
                        }
                        deleteTarget = null
                    }
                ) {
                    Text("Delete", color = Color(0xFFB3261E))
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    selectedEventForAttendees?.let { event ->
        EventAttendeesDialog(
            ownerKey = ownerKey,
            event = event,
            onDismiss = { selectedEventForAttendees = null }
        )
    }
}

@Composable
private fun EventAttendeesDialog(
    ownerKey: String,
    event: ManagedEvent,
    onDismiss: () -> Unit
) {
    var attendees by remember(event.id) { mutableStateOf(emptyList<EventAttendee>()) }
    var isLoading by remember(event.id) { mutableStateOf(true) }
    var errorMessage by remember(event.id) { mutableStateOf<String?>(null) }

    DisposableEffect(ownerKey, event.id) {
        val ref = FirebaseDatabase.getInstance()
            .getReference("eventRegistrations")
            .child(ownerKey)
            .child(event.id)

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                attendees = snapshot.children.map { registration ->
                    EventAttendee(
                        id = registration.key.orEmpty(),
                        name = registration.child("fullName")
                            .getValue(String::class.java).orEmpty(),
                        email = registration.child("attendeeEmail")
                            .getValue(String::class.java).orEmpty(),
                        course = registration.child("course")
                            .getValue(String::class.java).orEmpty()
                    )
                }
                isLoading = false
            }

            override fun onCancelled(error: DatabaseError) {
                isLoading = false
                errorMessage = error.message
            }
        }

        ref.addValueEventListener(listener)
        onDispose { ref.removeEventListener(listener) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Event registrations") },
        text = {
            Column {
                Text(
                    event.title,
                    color = ManageMuted,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(10.dp))

                when {
                    isLoading -> CircularProgressIndicator()
                    errorMessage != null -> Text(errorMessage.orEmpty())
                    attendees.isEmpty() -> Text("No one has registered yet.")
                    else -> LazyColumn(
                        modifier = Modifier.heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(attendees, key = { it.id }) { attendee ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        ManageBackground,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(12.dp)
                            ) {
                                Text(
                                    attendee.name.ifBlank { "Student" },
                                    color = ManageInk,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (attendee.email.isNotBlank()) {
                                    Text(
                                        attendee.email,
                                        color = ManageMuted,
                                        fontSize = 12.sp
                                    )
                                }
                                if (attendee.course.isNotBlank()) {
                                    Text(
                                        attendee.course,
                                        color = ManageMuted,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun ManageEmptyState(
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
        Text(title, color = ManageInk, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text(message, color = ManageMuted, fontSize = 13.sp)
    }
}