package com.example.data

import android.content.Context
import android.net.Uri
import com.example.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class ProfileRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences("jee_mocks_profile", Context.MODE_PRIVATE)
    private val photoFile = File(context.filesDir, "profile_photo.jpg")

    fun loadProfile(): UserProfile {
        val existingPhoto = if (photoFile.exists() && photoFile.length() > 0L) {
            photoFile.absolutePath
        } else {
            null
        }
        return UserProfile(
            name = prefs.getString(KEY_NAME, "").orEmpty(),
            photoPath = existingPhoto,
            studentClass = prefs.getString(KEY_CLASS, "Class 12").orEmpty(),
            dob = prefs.getString(KEY_DOB, "").orEmpty(),
            isSaved = prefs.getBoolean(KEY_SAVED, false)
        )
    }

    suspend fun saveProfile(name: String, studentClass: String, dob: String, newPhotoUri: Uri?): UserProfile =
        withContext(Dispatchers.IO) {
            if (newPhotoUri != null) {
                runCatching {
                    context.contentResolver.openInputStream(newPhotoUri)?.use { input ->
                        photoFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                }
            }
            val finalPhotoPath = if (photoFile.exists() && photoFile.length() > 0L) {
                photoFile.absolutePath
            } else {
                null
            }
            prefs.edit()
                .putString(KEY_NAME, name.trim())
                .putString(KEY_CLASS, studentClass)
                .putString(KEY_DOB, dob)
                .putBoolean(KEY_SAVED, true)
                .apply()

            UserProfile(
                name = name.trim(),
                photoPath = finalPhotoPath,
                studentClass = studentClass,
                dob = dob,
                isSaved = true
            )
        }

    companion object {
        private const val KEY_NAME = "profile_name"
        private const val KEY_CLASS = "profile_class"
        private const val KEY_DOB = "profile_dob"
        private const val KEY_SAVED = "profile_saved"
    }
}
