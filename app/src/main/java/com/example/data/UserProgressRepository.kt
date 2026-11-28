package com.example.data

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.model.GameState
import com.example.model.GameTheme
import com.example.model.LevelsRepository
import com.example.model.PuzzleType
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class UserProgressDocument(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String? = null,
    val unlockedLevel: Long = 1L,
    val totalStars: Long = 0L,
    val levelStars: Map<String, Long> = emptyMap(),
    val numberUnlockedLevel: Long = 1L,
    val numberLevelStars: Map<String, Long> = emptyMap(),
    val activeMode: String = PuzzleType.COLORS.name,
    val selectedTheme: String = GameTheme.NEON_ARCADE.name,
    val hearts: Long = GameState.MAX_HEARTS.toLong(),
    val nextHeartAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toColorLevelStarsIntMap(): Map<Int, Int> = parseStarsMap(levelStars)

    fun toNumberLevelStarsIntMap(): Map<Int, Int> = parseStarsMap(numberLevelStars)

    fun toPuzzleType(): PuzzleType {
        return PuzzleType.entries.firstOrNull { it.name == activeMode } ?: PuzzleType.COLORS
    }

    fun toGameTheme(): GameTheme {
        return GameTheme.entries.firstOrNull { it.name == selectedTheme } ?: GameTheme.NEON_ARCADE
    }

    private fun parseStarsMap(rawMap: Map<String, Long>): Map<Int, Int> {
        val result = mutableMapOf<Int, Int>()
        rawMap.forEach { (k, v) ->
            val lvl = k.toIntOrNull()
            val star = (v as? Number)?.toInt()
            if (lvl != null && star != null && lvl in 1..LevelsRepository.LEVELS_PER_SIDE) {
                result[lvl] = star.coerceIn(1, 3)
            }
        }
        return result
    }
}

class UserProgressRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserProgress(userId: String): Flow<UserProgressDocument?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user read." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) {
                        null
                    } else {
                        snapshot.toObject(
                            UserProgressDocument::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun syncProgress(
        userId: String,
        displayName: String?,
        colorUnlockedLevel: Int,
        colorLevelStars: Map<Int, Int>,
        numberUnlockedLevel: Int,
        numberLevelStars: Map<Int, Int>,
        activeMode: PuzzleType,
        selectedTheme: GameTheme,
        hearts: Int,
        nextHeartAtMillis: Long
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path

            val sanitizedColorUnlocked = colorUnlockedLevel.coerceIn(1, LevelsRepository.LEVELS_PER_SIDE).toLong()
            val sanitizedNumberUnlocked = numberUnlockedLevel.coerceIn(1, LevelsRepository.LEVELS_PER_SIDE).toLong()
            val sanitizedColorStars = sanitizeStarsMap(colorLevelStars)
            val sanitizedNumberStars = sanitizeStarsMap(numberLevelStars)
            val totalStars = (sanitizedColorStars.values.sum() + sanitizedNumberStars.values.sum())
                .coerceIn(0L, 6000L)
            val cleanDisplayName = displayName?.trim()?.take(80)?.takeIf { it.isNotEmpty() }
            val sanitizedHearts = hearts.coerceIn(0, GameState.MAX_HEARTS).toLong()
            val sanitizedNextHeartAt = nextHeartAtMillis.coerceAtLeast(0L)

            val existing = docRef.get().await()
            if (!existing.exists()) {
                val createPayload = buildMap<String, Any> {
                    put("userId", uid)
                    if (cleanDisplayName != null) put("displayName", cleanDisplayName)
                    put("unlockedLevel", sanitizedColorUnlocked)
                    put("totalStars", totalStars)
                    put("levelStars", sanitizedColorStars)
                    put("numberUnlockedLevel", sanitizedNumberUnlocked)
                    put("numberLevelStars", sanitizedNumberStars)
                    put("activeMode", activeMode.name)
                    put("selectedTheme", selectedTheme.name)
                    put("hearts", sanitizedHearts)
                    put("nextHeartAtMillis", sanitizedNextHeartAt)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(createPayload).await()
            } else {
                val updatePayload = buildMap<String, Any> {
                    if (cleanDisplayName != null) put("displayName", cleanDisplayName)
                    put("unlockedLevel", sanitizedColorUnlocked)
                    put("totalStars", totalStars)
                    put("levelStars", sanitizedColorStars)
                    put("numberUnlockedLevel", sanitizedNumberUnlocked)
                    put("numberLevelStars", sanitizedNumberStars)
                    put("activeMode", activeMode.name)
                    put("selectedTheme", selectedTheme.name)
                    put("hearts", sanitizedHearts)
                    put("nextHeartAtMillis", sanitizedNextHeartAt)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    private fun sanitizeStarsMap(stars: Map<Int, Int>): Map<String, Long> = buildMap {
        stars.entries
            .filter { it.key in 1..LevelsRepository.LEVELS_PER_SIDE && it.value in 1..3 }
            .take(LevelsRepository.LEVELS_PER_SIDE)
            .forEach { (lvl, star) ->
                put(lvl.toString(), star.toLong())
            }
    }
}
