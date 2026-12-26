package app.campusnewsevents.tejaswinis3567095

import android.widget.Toast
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

@Composable
fun UserProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val email = AppUserData.getUserEmail(context).orEmpty()
    val userKey = remember(email) { email.replace(".", ",") }

    var fullName by remember(email) { mutableStateOf("") }
    var course by remember(email) { mutableStateOf("") }
    var academicYear by remember(email) { mutableStateOf("") }
    var isLoading by remember(email) { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    DisposableEffect(userKey) {
        if (email.isBlank()) {
            isLoading = false
            errorMessage = "No logged-in user was found."
            onDispose { }
        } else {
            val userRef = FirebaseDatabase.getInstance()
                .getReference("UsersData")
                .child(userKey)

            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (!snapshot.exists()) {
                        errorMessage = "Your profile could not be found."
                    } else {
                        fullName = snapshot.child("fullName")
                            .getValue(String::class.java).orEmpty()
                        course = snapshot.child("course")
                            .getValue(String::class.java).orEmpty()
                        academicYear = snapshot.child("academicYear")
                            .getValue(String::class.java).orEmpty()
                        errorMessage = null
                    }
                    isLoading = false
                }

                override fun onCancelled(error: DatabaseError) {
                    isLoading = false
                    errorMessage = error.message
                }
            }

            userRef.addValueEventListener(listener)
            onDispose {
                userRef.removeEventListener(listener)
            }
        }
    }

    Surface(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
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
                    fontSize = 25.sp
                )
                Text(
                    text = "My profile",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (isLoading) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Update your student information.",
                        fontSize = 14.sp
                    )

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Full name") }
                    )

                    OutlinedTextField(
                        value = course,
                        onValueChange = { course = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Course / department") }
                    )

                    OutlinedTextField(
                        value = academicYear,
                        onValueChange = { academicYear = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Academic year") }
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        readOnly = true,
                        label = { Text("Email") }
                    )

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage.orEmpty(),
                            color = androidx.compose.ui.graphics.Color(0xFFB3261E)
                        )
                    }

                    Button(
                        onClick = {
                            if (fullName.isBlank() || course.isBlank() || academicYear.isBlank()) {
                                errorMessage = "Please complete all profile fields."
                            } else {
                                isSaving = true
                                errorMessage = null

                                val updates = mapOf<String, Any>(
                                    "fullName" to fullName.trim(),
                                    "course" to course.trim(),
                                    "academicYear" to academicYear.trim()
                                )

                                FirebaseDatabase.getInstance()
                                    .getReference("UsersData")
                                    .child(userKey)
                                    .updateChildren(updates)
                                    .addOnSuccessListener {
                                        isSaving = false
                                        Toast.makeText(
                                            context,
                                            "Profile updated",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    .addOnFailureListener { error ->
                                        isSaving = false
                                        errorMessage =
                                            error.message ?: "Could not update your profile."
                                    }
                            }
                        },
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.height(20.dp),
                                strokeWidth = 2.dp
                            )
                            Text("  Saving…")
                        } else {
                            Text("Save changes")
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = onLogout,
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Log out")
                    }

                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}