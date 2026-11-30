package com.example.comtanruimingweatherlab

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

@Entity(tableName = "practice_rounds")
internal data class PracticeRound(
    @PrimaryKey val id: String,
    val correctCount: Int,
    val questionCount: Int
)

internal data class PracticeStats(
    val completedRounds: Int,
    val correctAnswers: Int,
    val totalQuestions: Int
)

@Dao
internal interface PracticeRoundDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(round: PracticeRound)

    @Query(
        """
        SELECT COUNT(*) AS completedRounds,
               COALESCE(SUM(correctCount), 0) AS correctAnswers,
               COALESCE(SUM(questionCount), 0) AS totalQuestions
        FROM practice_rounds
        """
    )
    fun observeStats(): Flow<PracticeStats>
}

@Database(entities = [PracticeRound::class], version = 1)
internal abstract class PracticeDatabase : RoomDatabase() {
    abstract fun practiceRoundDao(): PracticeRoundDao

    companion object {
        @Volatile
        private var instance: PracticeDatabase? = null

        fun getInstance(context: Context): PracticeDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PracticeDatabase::class.java,
                    "weather-lab.db"
                ).build().also { instance = it }
            }
    }
}

internal class PracticeRepository(private val dao: PracticeRoundDao) {
    fun observeStats(): Flow<PracticeStats> = dao.observeStats()

    suspend fun saveRound(round: PracticeRound) {
        dao.insert(round)
    }
}
