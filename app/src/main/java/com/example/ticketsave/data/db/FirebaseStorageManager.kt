package com.example.ticketsave.data.db

import android.net.Uri
import android.util.Log
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata

class FirebaseStorageManager {

    private val storage: FirebaseStorage by lazy { FirebaseStorage.getInstance() }

    fun uploadUserAvatar(
        firebaseUid: String,
        localAvatarUri: Uri,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        if (firebaseUid.isBlank()) {
            onFailure(IllegalArgumentException("Firebase UID is required to upload an avatar"))
            return
        }

        val avatarRef = storage.reference
            .child("avatars")
            .child(firebaseUid)
            .child("profile.jpg")
        val metadata = StorageMetadata.Builder()
            .setContentType("image/jpeg")
            .build()

        avatarRef.putFile(localAvatarUri, metadata)
            .continueWithTask { task ->
                if (!task.isSuccessful) {
                    throw task.exception ?: IllegalStateException("Avatar upload failed")
                }
                avatarRef.downloadUrl
            }
            .addOnSuccessListener { downloadUri ->
                onSuccess(downloadUri.toString())
            }
            .addOnFailureListener { error ->
                Log.e("FirebaseStorage", "Avatar upload failed for UID $firebaseUid", error)
                onFailure(error)
            }
    }
}
