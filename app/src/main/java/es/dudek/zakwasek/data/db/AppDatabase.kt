package es.dudek.zakwasek.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SessionEntity::class, SessionExerciseEntity::class, SetEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workouts(): WorkoutDao

    companion object {
        fun create(ctx: Context) = Room.databaseBuilder(ctx, AppDatabase::class.java, "zakwasek.db").build()
    }
}
