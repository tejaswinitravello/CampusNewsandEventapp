package app.campusnewsevents.tejaswinis3567095.manageapp

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

private fun eventOwnerFirebaseKey(email: String): String =
    Base64.encodeToString(
        email.trim().lowercase().toByteArray(Charsets.UTF_8),
        Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
    )

@Composable
fun AddCampusEventScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val posterEmail = AppUserData.getUserEmail(context).orEmpty()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var venue by remember { mutableStateOf("") }
    var organizer by remember { mutableStateOf("") }
    var selectedImage by remember { mutableStateOf<Uri?>(null) }

    var selectedCalendar by remember { mutableStateOf(Calendar.getInstance()) }
    var dateLabel by remember { mutableStateOf("") }
    var timeLabel by remember { mutableStateOf("") }

    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        selectedImage = uri
    }

    fun saveEvent(imageUrl: String) {
        val calendar = selectedCalendar
        val dateTimeFormat = SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            Locale.US
        ).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

        val eventData = mapOf(
            "title" to title.trim(),
            "description" to description.trim(),
            "dateLabel" to dateLabel,
            "dateTime" to dateTimeFormat.format(calendar.time),
            "time" to timeLabel,
            "venue" to venue.trim(),
            "organizer" to organizer.trim(),
            "imageUrl" to imageUrl,
            "postedByEmail" to posterEmail
        )

        val ownerKey = eventOwnerFirebaseKey(posterEmail)
        val eventsRef = FirebaseDatabase.getInstance()
            .getReference("eventsByUser")
            .child(ownerKey)

        val eventId = eventsRef.push().key
        if (eventId == null) {
            isSaving = false
            errorMessage = "Could not create an event ID. Please try again."
            return
        }

        eventsRef.child(eventId)
            .setValue(eventData)
            .addOnSuccessListener {
                isSaving = false
                onBack()
            }
            .addOnFailureListener { error ->
                isSaving = false
                errorMessage = error.message ?: "Could not save the event."
            }
    }

    fun publishEvent() {
        if (posterEmail.isBlank()) {
            errorMessage = "Sign in before posting an event."
            return
        }
        if (title.isBlank() || dateLabel.isBlank() || timeLabel.isBlank() ||
            venue.isBlank() || organizer.isBlank()
        ) {
            errorMessage = "Please complete the title, date, time, venue, and organizer."
            return
        }

        isSaving = true
        errorMessage = null

//        val imageUri = selectedImage
//        if (imageUri == null) {
//            saveEvent(imageUrl = "")
//        } else {
//            val ownerKey = eventOwnerFirebaseKey(posterEmail)
//            val imageRef = FirebaseStorage.getInstance()
//                .reference
//                .child("eventImages/$ownerKey/${UUID.randomUUID()}.jpg")
//
//            imageRef.putFile(imageUri)
//                .continueWithTask { uploadTask ->
//                    if (!uploadTask.isSuccessful) {
//                        throw uploadTask.exception
//                            ?: Exception("Image upload failed.")
//                    }
//                    imageRef.downloadUrl
//                }
//                .addOnSuccessListener { downloadUri ->
//                    saveEvent(imageUrl = downloadUri.toString())
//                }
//                .addOnFailureListener { error ->
//                    isSaving = false
//                    errorMessage = error.message ?: "Could not upload the event image."
//                }
//        }

        val imageUri = selectedImage

        if (imageUri == null) {
            saveEvent(imageUrl = "")
        } else {
            scope.launch {
                try {
                    val cloudinaryUrl = uploadImageToCloudinary(
                        context = context,
                        imageUri = imageUri
                    )
                    saveEvent(imageUrl = cloudinaryUrl)
                } catch (error: Exception) {
                    isSaving = false
                    errorMessage = error.message ?: "Could not upload the event image."
                }
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF7F8F4)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "←",
                    modifier = Modifier
                        .clickable(onClick = onBack)
                        .padding(end = 16.dp),
                    color = Color(0xFF1E2A24),
                    fontSize = 25.sp
                )
                Text(
                    text = "Add an event",
                    color = Color(0xFF1E2A24),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Share an upcoming campus event with students.",
                    color = Color(0xFF778078),
                    fontSize = 14.sp
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Event title *") }
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    label = { Text("Description") }
                )

                val dateDialog = DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        val updated = (selectedCalendar.clone() as Calendar).apply {
                            set(Calendar.YEAR, year)
                            set(Calendar.MONTH, month)
                            set(Calendar.DAY_OF_MONTH, day)
                        }
                        selectedCalendar = updated
                        dateLabel = SimpleDateFormat(
                            "MMM d, yyyy",
                            Locale.getDefault()
                        ).format(updated.time)
                    },
                    selectedCalendar.get(Calendar.YEAR),
                    selectedCalendar.get(Calendar.MONTH),
                    selectedCalendar.get(Calendar.DAY_OF_MONTH)
                )

                OutlinedButton(
                    onClick = { dateDialog.show() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (dateLabel.isBlank()) "Choose event date *" else dateLabel)
                }

                val timeDialog = TimePickerDialog(
                    context,
                    { _, hour, minute ->
                        val updated = (selectedCalendar.clone() as Calendar).apply {
                            set(Calendar.HOUR_OF_DAY, hour)
                            set(Calendar.MINUTE, minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        selectedCalendar = updated
                        timeLabel = SimpleDateFormat(
                            "h:mm a",
                            Locale.getDefault()
                        ).format(updated.time)
                    },
                    selectedCalendar.get(Calendar.HOUR_OF_DAY),
                    selectedCalendar.get(Calendar.MINUTE),
                    false
                )

                OutlinedButton(
                    onClick = { timeDialog.show() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (timeLabel.isBlank()) "Choose event time *" else timeLabel)
                }

                OutlinedTextField(
                    value = venue,
                    onValueChange = { venue = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Venue *") }
                )

                OutlinedTextField(
                    value = organizer,
                    onValueChange = { organizer = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Organizer *") }
                )

                if (selectedImage != null) {
                    AsyncImage(
                        model = selectedImage,
                        contentDescription = "Selected event image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }

                OutlinedButton(
                    onClick = { imagePicker.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (selectedImage == null) "Choose event image" else "Change image")
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage.orEmpty(),
                        color = Color(0xFFB3261E),
                        fontSize = 13.sp
                    )
                }

                Spacer(Modifier.height(8.dp))
            }

            Button(
                onClick = { publishEvent() },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .height(52.dp)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Text("  Publishing…")
                } else {
                    Text("Publish event")
                }
            }
        }
    }
}