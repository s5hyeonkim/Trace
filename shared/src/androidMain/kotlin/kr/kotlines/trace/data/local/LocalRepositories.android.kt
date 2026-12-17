package kr.kotlines.trace.data.local

import android.content.Context
import kr.kotlines.trace.data.UserProfileRepository

fun localUserProfiles(context: Context): UserProfileRepository =
    RoomUserProfileStore(openTraceDatabase(traceDatabaseBuilder(context)).userProfileDao())
