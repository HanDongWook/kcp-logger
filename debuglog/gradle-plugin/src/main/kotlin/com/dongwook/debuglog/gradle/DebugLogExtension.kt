package com.dongwook.debuglog.gradle

import com.dongwook.debuglog.LogLevel

open class DebugLogExtension {

    /**
     * 플러그인의 활성화 여부.
     */
    var enabled: Boolean = true

    /**
     * 주입될 로그의 출력 레벨 기본값은 [LogLevel.DEBUG].
     */
    var logLevel: LogLevel = LogLevel.DEBUG
}
