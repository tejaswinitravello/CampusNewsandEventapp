package app.campusnewsevents.tejaswinis3567095.manageapp

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

private const val CLOUDINARY_CLOUD_NAME = "hsk0ouhi"
private const val CLOUDINARY_UPLOAD_PRESET = "ml_default"

suspend fun uploadImageToCloudinary(
    context: Context,
    imageUri: Uri
): String = withContext(Dispatchers.IO) {
    val boundary = "CampusApp-${UUID.randomUUID()}"
    val connection = URL(
        "https://api.cloudinary.com/v1_1/$CLOUDINARY_CLOUD_NAME/image/upload"
    ).openConnection() as HttpURLConnection



    try {
        connection.requestMethod = "POST"
        connection.doOutput = true
        connection.connectTimeout = 15_000
        connection.readTimeout = 30_000
        connection.setRequestProperty(
            "Content-Type",
            "multipart/form-data; boundary=$boundary"
        )

        connection.outputStream.use { output ->
            fun writeTextPart(name: String, value: String) {
                output.write("--$boundary\r\n".toByteArray())
                output.write(
                    "Content-Disposition: form-data; name=\"$name\"\r\n\r\n"
                        .toByteArray()
                )
                output.write(value.toByteArray())
                output.write("\r\n".toByteArray())
            }

//            writeTextPart("upload_preset", CLOUDINARY_UPLOAD_PRESET)
//
//            val mimeType = context.contentResolver.getType(imageUri)
//                ?: "application/octet-stream"
//
//            output.write("--$boundary\r\n".toByteArray())
//            output.write(
//                "Content-Disposition: form-data; name=\"file\"; filename=\"event-image\"\r\n"
//                    .toByteArray()
//            )
//            output.write("Content-Type: $mimeType\r\n\r\n".toByteArray())

            val uniqueImageName = "campus_event_${UUID.randomUUID()}"

            val mimeType = context.contentResolver.getType(imageUri)
                ?: "application/octet-stream"

            val extension = when (mimeType.lowercase()) {
                "image/jpeg" -> "jpg"
                "image/png" -> "png"
                "image/webp" -> "webp"
                else -> "img"
            }

            writeTextPart("upload_preset", CLOUDINARY_UPLOAD_PRESET)
            writeTextPart("public_id", uniqueImageName)

            output.write("--$boundary\r\n".toByteArray())
            output.write(
                "Content-Disposition: form-data; name=\"file\"; filename=\"$uniqueImageName.$extension\"\r\n"
                    .toByteArray()
            )
            output.write("Content-Type: $mimeType\r\n\r\n".toByteArray())

            context.contentResolver.openInputStream(imageUri)?.use { input ->
                input.copyTo(output)
            } ?: error("Could not read the selected image.")

            output.write("\r\n--$boundary--\r\n".toByteArray())
            output.flush()
        }

        val responseCode = connection.responseCode
        val responseStream = if (responseCode in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }

        val responseText = responseStream
            ?.bufferedReader()
            ?.use { it.readText() }
            .orEmpty()

        if (responseCode !in 200..299) {
            val message = JSONObject(responseText)
                .optJSONObject("error")
                ?.optString("message")
                .orEmpty()

            error(message.ifBlank { "Cloudinary upload failed ($responseCode)." })
        }

        JSONObject(responseText)
            .optString("secure_url")
            .takeIf { it.isNotBlank() }
            ?: error("Cloudinary did not return an image URL.")
    } finally {
        connection.disconnect()
    }
}