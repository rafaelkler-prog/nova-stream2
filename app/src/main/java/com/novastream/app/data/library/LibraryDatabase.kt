package com.novastream.app.data.library

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "library_items")
data class LibraryItemEntity(
    @PrimaryKey val tmdbId: Int,
    val title: String,
    val mediaType: String,
    val posterPath: String?,
    val savedAt: Long = System.currentTimeMillis(),
    val lastPositionMs: Long = 0L,
    val watched: Boolean = false
)

@Dao
interface LibraryDao {
    @Query("SELECT * FROM library_items ORDER BY savedAt DESC")
    fun observeAll(): Flow<List<LibraryItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(item: LibraryItemEntity)

    @Query("DELETE FROM library_items WHERE tmdbId = :id")
    suspend fun remove(id: Int)

    @Query("UPDATE library_items SET lastPositionMs = :position WHERE tmdbId = :id")
    suspend fun updatePosition(id: Int, position: Long)

    @Query("UPDATE library_items SET watched = :watched WHERE tmdbId = :id")
    suspend fun setWatched(id: Int, watched: Boolean)
}

@Database(entities = [LibraryItemEntity::class], version = 1, exportSchema = true)
abstract class LibraryDatabase : RoomDatabase() {
    abstract fun libraryDao(): LibraryDao

    companion object {
        @Volatile private var INSTANCE: LibraryDatabase? = null

        fun get(context: Context): LibraryDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LibraryDatabase::class.java,
                    "nova-library.db"
                ).build().also { INSTANCE = it }
            }
    }
}
