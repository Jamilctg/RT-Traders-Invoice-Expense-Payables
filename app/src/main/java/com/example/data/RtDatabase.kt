package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        InvoiceEntity::class,
        ExpenseEntity::class,
        PayableEntity::class,
        CourierEntity::class,
        CategoryEntity::class,
        ProductEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class RtDatabase : RoomDatabase() {
    abstract fun rtDao(): RtDao

    companion object {
        @Volatile
        private var INSTANCE: RtDatabase? = null

        fun getInstance(context: Context): RtDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RtDatabase::class.java,
                    "rt_traders.db",
                )
                    // Never use fallbackToDestructiveMigration so user data is never wiped.
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
