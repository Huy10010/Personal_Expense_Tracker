package com.example.personalexpensetracker

import android.app.Application
import android.util.Log
import com.example.personalexpensetracker.data.database.AppDatabase
import com.example.personalexpensetracker.data.repository.CategoryRepositoryImpl
import com.example.personalexpensetracker.data.repository.ExpenseRepositoryImpl

class PersonalExpenseTrackerApplication : Application() {
    
    companion object {
        private const val TAG = "PET_App"
        private lateinit var instance: PersonalExpenseTrackerApplication
        
        fun getInstance(): PersonalExpenseTrackerApplication {
            return instance
        }
    }
    
    // Lazy initialize database on first access
    val database by lazy {
        Log.d(TAG, "Initializing database...")
        try {
            AppDatabase.getDatabase(this).also {
                Log.d(TAG, "Database initialized successfully")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize database", e)
            throw e
        }
    }
    
    val expenseRepository by lazy {
        Log.d(TAG, "Initializing expense repository...")
        try {
            ExpenseRepositoryImpl(database.expenseDao()).also {
                Log.d(TAG, "Expense repository initialized successfully")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize expense repository", e)
            throw e
        }
    }
    
    val categoryRepository by lazy {
        Log.d(TAG, "Initializing category repository...")
        try {
            CategoryRepositoryImpl(database.categoryDao()).also {
                Log.d(TAG, "Category repository initialized successfully")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize category repository", e)
            throw e
        }
    }
    
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Application onCreate() called")
        instance = this
        Log.d(TAG, "Application instance set")
    }
}
