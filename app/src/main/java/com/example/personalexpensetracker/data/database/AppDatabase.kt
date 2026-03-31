package com.example.personalexpensetracker.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.personalexpensetracker.data.database.dao.CategoryDao
import com.example.personalexpensetracker.data.database.dao.ExpenseDao
import com.example.personalexpensetracker.data.models.Category
import com.example.personalexpensetracker.data.models.CategoryDefaults
import com.example.personalexpensetracker.data.models.Expense

@Database(
    entities = [Expense::class, Category::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pet_tracker_database"
                )
                    .addCallback(DatabaseCallback(context))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    /**
      * Callback to populate predefined categories on first creation
      */
    private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // Insert predefined categories when database is created
            val categories = CategoryDefaults.PREDEFINED_CATEGORIES
            val insertStatement = db.compileStatement(
                """
                INSERT INTO categories (name, icon, colorHex, isDefault, "order")
                VALUES (?, ?, ?, ?, ?)
                """.trimIndent()
            )

            categories.forEach { category ->
                insertStatement.bindString(1, category.name)
                insertStatement.bindString(2, category.icon)
                insertStatement.bindString(3, category.colorHex)
                insertStatement.bindLong(4, if (category.isDefault) 1 else 0)
                insertStatement.bindLong(5, category.order.toLong())
                insertStatement.executeInsert()
            }
        }
    }
}
