package com.example.threadslite.data.repository

import com.example.threadslite.data.model.User
import com.example.threadslite.util.Constants
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Handles all Firebase Authentication operations and initial user profile creation.
 *
 * Dependencies are injected with Firebase singletons as defaults so the class
 * can be instantiated without a DI framework, yet remains testable.
 */
class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    // ─── Registration ──────────────────────────────────────────────────────────

    /**
     * Creates a new Firebase Auth account and writes the user profile to Firestore.
     *
     * @return [Result.success] with the created [User] on success,
     *         [Result.failure] with a descriptive exception on any error.
     */
    suspend fun register(
        email: String,
        password: String,
        username: String
    ): Result<User> = runCatching {
        // --- Input validation ---
        require(email.isNotBlank())     { "Email must not be blank." }
        require(password.isNotBlank())  { "Password must not be blank." }
        require(username.isNotBlank())  { "Username must not be blank." }

        // --- Create Firebase Auth account ---
        val authResult = auth
            .createUserWithEmailAndPassword(email.trim(), password)
            .await()

        val firebaseUser = authResult.user
            ?: throw IllegalStateException("Firebase Auth returned a null user after registration.")

        // --- Build the domain model ---
        val user = User(
            uid       = firebaseUser.uid,
            username  = username.trim(),
            email     = email.trim(),
            avatarUrl = "",
            createdAt = Timestamp.now()
        )

        // --- Persist to Firestore: users/{uid} ---
        db.collection(Constants.COLLECTION_USERS)
            .document(firebaseUser.uid)
            .set(user)
            .await()

        user
    }

    // ─── Login ─────────────────────────────────────────────────────────────────

    /**
     * Signs in an existing user with email and password.
     *
     * @return [Result.success] with the authenticated [FirebaseUser] on success,
     *         [Result.failure] with the underlying Firebase exception on failure.
     */
    suspend fun login(
        email: String,
        password: String
    ): Result<FirebaseUser> = runCatching {
        // --- Input validation ---
        require(email.isNotBlank())    { "Email must not be blank." }
        require(password.isNotBlank()) { "Password must not be blank." }

        val authResult = auth
            .signInWithEmailAndPassword(email.trim(), password)
            .await()

        authResult.user
            ?: throw IllegalStateException("Firebase Auth returned a null user after sign-in.")
    }

    // ─── Session management ────────────────────────────────────────────────────

    /** Signs out the current user from Firebase Auth. */
    fun logout() {
        auth.signOut()
    }

    /** Returns the UID of the currently signed-in user, or null if not signed in. */
    fun getCurrentUserId(): String? = auth.currentUser?.uid

    /** Returns the raw [FirebaseUser] object, or null if not signed in. */
    fun getCurrentFirebaseUser(): FirebaseUser? = auth.currentUser

    /** Returns true if a user is currently signed in. */
    fun isLoggedIn(): Boolean = auth.currentUser != null
}
