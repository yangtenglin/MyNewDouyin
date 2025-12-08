package com.bytedance.mynewdouyin.data.local.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {
    val MIGRATION_8_9 = object : Migration(8, 9) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("ALTER TABLE friend ADD COLUMN photoOne TEXT")
            database.execSQL("ALTER TABLE friend ADD COLUMN photoTwo TEXT")
            database.execSQL("ALTER TABLE friend ADD COLUMN photoThree TEXT")
        }
    }
}