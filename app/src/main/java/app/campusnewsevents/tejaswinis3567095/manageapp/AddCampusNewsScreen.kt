package app.campusnewsevents.tejaswinis3567095.manageapp

import android.net.Uri
import android.util.Base64
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.campusnewsevents.tejaswinis3567095.AppUserData
import app.campusnewsevents.tejaswinis3567095.LoginScreen
import coil.compose.AsyncImage
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private fun newsOwnerFirebaseKey(email: String): String =
    Base64.encodeToString(
        email.trim().lowercase().toByteArray(Charsets.UTF_8),
        Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
    )

@Composable
fun AddCampusNewsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authorEmail = AppUserData.getUserEmail(context).orEmpty()

    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var selectedImage by remember { mutableStateOf<Uri?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    val categories = listOf(
        "Academics",
        "Accessibility",
        "Announcements",
        "Arts & Culture",
        "Campus Facilities",
        "Career & Jobs",
        "Clubs & Societies",
        "Community Service",
        "Dining",
        "Financial Aid",
        "Health & Wellness",
        "Housing",
        "International Students",
        "Lectures & Talks",
        "Library",
        "Research",
        "Sports",
        "Student Media",
        "Sustainability",
        "Transportation"
    )

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        selectedImage = uri
    }

    fun saveNews(imageUrl: String) {
        val timestamp = SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            Locale.US
        ).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())

        val newsData = mapOf(
            "title" to title.trim(),
            "category" to category.trim(),
            "summary" to summary.trim(),
            "body" to body.trim(),
            "imageUrl" to imageUrl,
            "publishedAt" to timestamp,
            "postedByEmail" to authorEmail
        )

        FirebaseDatabase.getInstance()
            .getReference("newsByUser")
            .child(newsOwnerFirebaseKey(authorEmail))
            .push()
            .setValue(newsData)
            .addOnSuccessListener {
                isSaving = false
                onBack()
            }
            .addOnFailureListener { error ->
                isSaving = false
                errorMessage = error.message ?: "Could not publish the news."
            }
    }

    fun publishNews() {
        if (authorEmail.isBlank()) {
            errorMessage = "Sign in before posting news."
            return
        }
        if (title.isBlank() || category.isBlank() || summary.isBlank() || body.isBlank()) {
            errorMessage = "Please complete the title, category, summary, and article."
            return
        }

        isSaving = true
        errorMessage = null

        val imageUri = selectedImage
        if (imageUri == null) {
            Log.e("Test","Saving News without Image")

            saveNews(imageUrl = "")
        } else {
            scope.launch {
                try {
                    Log.e("Test","Saving Image with News - $imageUri")

                    val imageUrl = uploadImageToCloudinary(context, imageUri)

                    Log.e("Test","Cloud Url after upload - $imageUrl")

                    saveNews(imageUrl)
                } catch (error: Exception) {
                    isSaving = false
                    errorMessage = error.message ?: "Could not upload the image."
                }
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
        color = NewsScreenBackground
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
                    color = NewsScreenInk,
                    fontSize = 25.sp
                )
                Text(
                    text = "Post campus news",
                    color = NewsScreenInk,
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
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Headline *") }
                )

                Column {
                    OutlinedButton(
                        onClick = { categoryMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(category.ifBlank { "Choose category *" })
                    }

                    DropdownMenu(
                        expanded = categoryMenuExpanded,
                        onDismissRequest = { categoryMenuExpanded = false }
                    ) {
                        categories.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    category = option
                                    categoryMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    label = { Text("Short summary *") }
                )

                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 6,
                    label = { Text("Full article *") }
                )

                if (selectedImage != null) {
                    AsyncImage(
                        model = selectedImage,
                        contentDescription = "Selected news image",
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
                    Text(if (selectedImage == null) "Choose article image" else "Change image")
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage.orEmpty(),
                        color = androidx.compose.ui.graphics.Color(0xFFB3261E),
                        fontSize = 13.sp
                    )
                }

                Spacer(Modifier.height(8.dp))
            }

            Button(
                onClick = { publishNews() },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .height(52.dp)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .height(20.dp),
                        strokeWidth = 2.dp
                    )
                    Text("Publishing…")
                } else {
                    Text("Publish news")
                }
            }
        }
    }
}