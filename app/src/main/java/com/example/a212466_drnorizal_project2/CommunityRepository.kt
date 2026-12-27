package com.example.a212466_drnorizal_project2

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

data class CommunityPost(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val author: String = "Student",
    val timestamp: Long = 0L
)

class CommunityRepository {

    private val collection = FirebaseFirestore.getInstance()
        .collection("community_posts")

    // 1. READ (Real-time)
    fun observePosts(
        onUpdate: (List<CommunityPost>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration {
        return collection
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error.localizedMessage ?: "Failed to connect to Firebase")
                    return@addSnapshotListener
                }

                val posts = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(CommunityPost::class.java)?.copy(id = doc.id)
                } ?: emptyList()

                onUpdate(posts)
            }
    }

    // 2. CREATE
    fun sharePost(
        title: String,
        content: String,
        author: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val data = hashMapOf(
            "title" to title.trim(),
            "content" to content.trim(),
            "author" to author.trim().ifBlank { "Student" },
            "timestamp" to System.currentTimeMillis()
        )

        collection.add(data)
            .addOnSuccessListener {
                onResult(true, "Shared to Community Hub!")
            }
            .addOnFailureListener { e ->
                onResult(false, e.localizedMessage ?: "Failed to share post")
            }
    }

    // 3. DELETE
    fun deletePost(
        postId: String,
        onResult: (Boolean, String) -> Unit
    ) {
        if (postId.isBlank()) {
            onResult(false, "Invalid post ID")
            return
        }

        collection.document(postId)
            .delete()
            .addOnSuccessListener {
                onResult(true, "Post deleted")
            }
            .addOnFailureListener { e ->
                onResult(false, e.localizedMessage ?: "Failed to delete post")
            }
    }
}