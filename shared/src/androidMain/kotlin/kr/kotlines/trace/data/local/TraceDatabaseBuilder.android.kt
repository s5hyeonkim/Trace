package kr.kotlines.trace.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

fun traceDatabaseBuilder(context: Context): RoomDatabase.Builder<TraceDatabase> {
    val dbFile = context.applicationContext.getDatabasePath("trace.db")
    return Room.databaseBuilder<TraceDatabase>(
        context = context.applicationContext,
        name = dbFile.absolutePath,
    )
}
