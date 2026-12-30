package kr.kotlines.trace.ui

import androidx.compose.runtime.Composable

/** 앱이 앞에 있으면 true. 문항 시간은 뒤에 있을 때 더하지 않는다. */
@Composable
expect fun rememberIsAppForeground(): Boolean
