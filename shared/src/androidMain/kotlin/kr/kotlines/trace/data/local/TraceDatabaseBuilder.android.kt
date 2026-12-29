package kr.kotlines.trace.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

fun traceDatabasePath(context: Context): String =
    context.applicationContext.getDatabasePath("trace.db").absolutePath

fun traceDatabaseBuilder(context: Context): RoomDatabase.Builder<TraceDatabase> =
    Room.databaseBuilder<TraceDatabase>(
        context = context.applicationContext,
        name = traceDatabasePath(context),
    )
