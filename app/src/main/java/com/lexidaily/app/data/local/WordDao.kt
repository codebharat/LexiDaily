package com.lexidaily.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {

    @Query("SELECT * FROM word_history ORDER BY fetchedAtMillis DESC")
    fun observeAll(): Flow<List<WordEntity>>

    @Query("SELECT * FROM word_history WHERE isFavorite = 1 ORDER BY fetchedAtMillis DESC")
    fun observeFavorites(): Flow<List<WordEntity>>

    @Query("SELECT * FROM word_history WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<WordEntity?>

    @Query("SELECT * FROM word_history WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): WordEntity?

    @Query("SELECT * FROM word_history WHERE LOWER(word) = LOWER(:word) ORDER BY fetchedAtMillis DESC LIMIT 1")
    suspend fun findByWord(word: String): WordEntity?

    @Query("SELECT * FROM word_history ORDER BY fetchedAtMillis DESC LIMIT 1")
    suspend fun getLatest(): WordEntity?

    @Query("SELECT LOWER(word) FROM word_history ORDER BY fetchedAtMillis DESC LIMIT :limit")
    suspend fun getRecentWords(limit: Int = 60): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WordEntity): Long

    @Query("UPDATE word_history SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)

    @Query("UPDATE word_history SET fetchedAtMillis = :fetchedAtMillis, shownDate = :shownDate, isDailyWord = :isDailyWord WHERE id = :id")
    suspend fun touchEntry(id: Long, fetchedAtMillis: Long, shownDate: String, isDailyWord: Boolean)

    @Query("DELETE FROM word_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM word_history WHERE isFavorite = 0 AND id != :keepId")
    suspend fun clearNonFavoriteHistory(keepId: Long)
}
