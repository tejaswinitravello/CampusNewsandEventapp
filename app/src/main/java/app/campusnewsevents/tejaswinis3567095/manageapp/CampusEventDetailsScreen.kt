package app.campusnewsevents.tejaswinis3567095.manageapp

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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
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
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener


@Composable
fun CampusEventDetailsScreen(
    eventPath: String,
    attendeeEmail: String,
    onBack: () -> Unit
) {
    var event by remember(eventPath) { mutableStateOf<CampusEvent?>(null) }
    var isLoading by remember(eventPath) { mutableStateOf(true) }
    var errorMessage by remember(eventPath) { mutableStateOf<String?>(null) }
    var isRegistered by remember(eventPath, attendeeEmail) { mutableStateOf(false) }
    var registrationMessage by remember { mutableStateOf<String?>(null) }
    var isRegistering by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val attendeeEmail = AppUserData.getUserEmail(context).orEmpty()

    var showRegistrationDialog by remember(eventPath) {
        mutableStateOf(false)
    }

    DisposableEffect(eventPath, attendeeEmail) {
        val parts = eventPath.split("/")

        if (parts.size != 2 || parts.any { it.isBlank() }) {
            isLoading = false
            errorMessage = "Invalid event reference."
            onDispose { }
        } else {
            val database = FirebaseDatabase.getInstance()
            val eventRef = database.getReference("eventsByUser")
                .child(parts[0])
                .child(parts[1])
            val registrationRef = database.getReference("eventRegistrations")
                .child(parts[0])
                .child(parts[1])
                .child(attendeeEmailKey(attendeeEmail))

            val eventListener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (!snapshot.exists()) {
                        event = null
                        errorMessage = "This event is no longer available."
                    } else {
                        event = CampusEvent(
                            path = eventPath,
                            title = snapshot.child("title").getValue(String::class.java).orEmpty(),
                            dateLabel = snapshot.child("dateLabel").getValue(String::class.java).orEmpty(),
                            dateTime = snapshot.child("dateTime").getValue(String::class.java).orEmpty(),
                            time = snapshot.child("time").getValue(String::class.java).orEmpty(),
                            venue = snapshot.child("venue").getValue(String::class.java).orEmpty(),
                            organizer = snapshot.child("organizer").getValue(String::class.java).orEmpty(),
                            imageUrl = snapshot.child("imageUrl").getValue(String::class.java).orEmpty(),
                            description = snapshot.child("description").getValue(String::class.java).orEmpty(),
                            postedByEmail = snapshot.child("postedByEmail").getValue(String::class.java).orEmpty()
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

            val registrationListener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    isRegistered = snapshot.exists()
                }

                override fun onCancelled(error: DatabaseError) {
                    registrationMessage = error.message
                }
            }

            eventRef.addValueEventListener(eventListener)
            registrationRef.addValueEventListener(registrationListener)

            onDispose {
                eventRef.removeEventListener(eventListener)
                registrationRef.removeEventListener(registrationListener)
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
        color = EventPageBackground
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "←",
                    modifier = Modifier
                        .clickable(onClick = onBack)
                        .padding(end = 16.dp),
                    color = EventPageInk,
                    fontSize = 25.sp
                )
                Text(
                    "Event details",
                    color = EventPageInk,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            when {
                isLoading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = EventPageGreen)
                }

                errorMessage != null -> EventEmptyState(
                    title = "Couldn’t load event",
                    message = errorMessage.orEmpty()
                )

                event != null -> {
                    val loadedEvent = event!!

                    Column(modifier = Modifier.weight(1f)) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp)
                        ) {
                            if (loadedEvent.imageUrl.isNotBlank()) {
                                AsyncImage(
                                    model = loadedEvent.imageUrl,
                                    contentDescription = loadedEvent.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color(0xFFDCE9DF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("📅", fontSize = 48.sp)
                                }
                            }

                            Text(
                                loadedEvent.dateLabel.ifBlank { "Upcoming event" },
                                color = EventPageGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 20.dp)
                            )
                            Text(
                                loadedEvent.title,
                                color = EventPageInk,
                                fontSize = 26.sp,
                                lineHeight = 32.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 6.dp)
                            )

//                            EventInfoRow("◷", loadedEvent.time)
//                            EventInfoRow("⌖", loadedEvent.venue)
//                            EventInfoRow("♙", loadedEvent.organizer)

                            EventInfoCard(
                                date = loadedEvent.dateLabel,
                                time = loadedEvent.time,
                                venue = loadedEvent.venue,
                                organizer = loadedEvent.organizer
                            )

                            Spacer(Modifier.height(20.dp))

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.White)
                                    .padding(18.dp)
                            ) {
                                Text(
                                    text = "About this event",
                                    color = EventPageInk,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    text = loadedEvent.description.ifBlank {
                                        "More information about this event will be shared by the organizer."
                                    },
                                    color = EventPageMuted,
                                    fontSize = 14.sp,
                                    lineHeight = 22.sp
                                )

                                if (loadedEvent.organizer.isNotBlank()) {
                                    Spacer(Modifier.height(16.dp))
                                    Text(
                                        text = "Organized by",
                                        color = EventPageMuted,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = loadedEvent.organizer,
                                        color = EventPageInk,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(top = 3.dp)
                                    )
                                }
                            }

                            if (loadedEvent.description.isNotBlank()) {
                                Text(
                                    text = "About this event",
                                    color = EventPageInk,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 22.dp)
                                )
                                Text(
                                    text = loadedEvent.description,
                                    color = EventPageMuted,
                                    fontSize = 14.sp,
                                    lineHeight = 22.sp,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White)
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                        ) {
                            if (registrationMessage != null) {
                                Text(
                                    text = registrationMessage.orEmpty(),
                                    color = Color(0xFFB3261E),
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }

                            if (isRegistered) {
                                OutlinedButton(
                                    onClick = {},
                                    enabled = false,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("You’re registered")
                                }
                            } else {

                                Button(
                                    onClick = {
                                        if (attendeeEmail.isBlank()) {
                                            registrationMessage = "Sign in with an email address to register."
                                        } else {
                                            showRegistrationDialog = true
                                        }
                                    },
                                    enabled = !isRegistering,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Register for event")
                                }
//                                Button(
//                                    onClick = {
//                                        val parts = eventPath.split("/")
//                                        if (parts.size == 2 && attendeeEmail.isNotBlank()) {
//                                            isRegistering = true
//                                            val attendeeKey = attendeeEmailKey(attendeeEmail)
//                                            val registration = mapOf(
//                                                "attendeeEmail" to attendeeEmail,
//                                                "registeredAt" to ServerValue.TIMESTAMP
//                                            )
//
//                                            FirebaseDatabase.getInstance()
//                                                .getReference("eventRegistrations")
//                                                .child(parts[0])
//                                                .child(parts[1])
//                                                .child(attendeeKey)
//                                                .setValue(registration)
//                                                .addOnSuccessListener {
//                                                    isRegistering = false
//                                                    isRegistered = true
//                                                    registrationMessage = "Registration confirmed."
//                                                }
//                                                .addOnFailureListener { error ->
//                                                    isRegistering = false
//                                                    registrationMessage =
//                                                        error.message ?: "Registration failed."
//                                                }
//                                        } else {
//                                            registrationMessage =
//                                                "Sign in with an email address to register."
//                                        }
//                                    },
//                                    enabled = !isRegistering,
//                                    modifier = Modifier.fillMaxWidth()
//                                ) {
//                                    Text(
//                                        if (isRegistering) "Registering…"
//                                        else "Register for event"
//                                    )
//                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRegistrationDialog) {
        EventRegistrationDialog(
            attendeeEmail = attendeeEmail,
            isSubmitting = isRegistering,
            onDismiss = { showRegistrationDialog = false },
            onSubmit = { fullName, course ->
                val parts = eventPath.split("/")

                if (parts.size == 2) {
                    isRegistering = true

                    val registration = mapOf(
                        "attendeeEmail" to attendeeEmail,
                        "fullName" to fullName,
                        "course" to course,
                        "registeredAt" to ServerValue.TIMESTAMP
                    )

                    FirebaseDatabase.getInstance()
                        .getReference("eventRegistrations")
                        .child(parts[0])
                        .child(parts[1])
                        .child(attendeeEmailKey(attendeeEmail))
                        .setValue(registration)
                        .addOnSuccessListener {
                            isRegistering = false
                            isRegistered = true
                            showRegistrationDialog = false
                            registrationMessage = "Registration confirmed."
                        }
                        .addOnFailureListener { error ->
                            isRegistering = false
                            registrationMessage =
                                error.message ?: "Registration failed."
                        }
                } else {
                    registrationMessage = "This event reference is invalid."
                }
            }
        )
    }
}

@Composable
private fun EventRegistrationDialog(
    attendeeEmail: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (fullName: String, course: String) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = {
            if (!isSubmitting) onDismiss()
        },
        title = { Text("Register for event") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Full name") }
                )

                OutlinedTextField(
                    value = attendeeEmail,
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    readOnly = true,
                    label = { Text("Email") }
                )

                OutlinedTextField(
                    value = course,
                    onValueChange = { course = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Course or department") }
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = fullName.isNotBlank() && !isSubmitting,
                onClick = { onSubmit(fullName.trim(), course.trim()) }
            ) {
                Text(if (isSubmitting) "Submitting…" else "Confirm registration")
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun EventInfoCard(
    date: String,
    time: String,
    venue: String,
    organizer: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        if (date.isNotBlank()) EventDetailRow("📅", "Date", date)
        if (time.isNotBlank()) EventDetailRow("◷", "Time", time)
        if (venue.isNotBlank()) EventDetailRow("⌖", "Venue", venue)
        if (organizer.isNotBlank()) EventDetailRow("♙", "Organizer", organizer)
    }
}

@Composable
private fun EventDetailRow(
    icon: String,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, fontSize = 18.sp)
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(label, color = EventPageMuted, fontSize = 11.sp)
            Text(
                value,
                color = EventPageInk,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

