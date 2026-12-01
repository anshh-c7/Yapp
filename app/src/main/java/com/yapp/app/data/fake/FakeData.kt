package com.yapp.app.data.fake

import com.yapp.app.domain.model.ActivityEntry
import com.yapp.app.domain.model.ActivitySummary
import com.yapp.app.domain.model.ForwardingCode
import com.yapp.app.domain.model.ForwardingState
import com.yapp.app.domain.model.Language
import com.yapp.app.domain.model.Scenario
import com.yapp.app.domain.model.ScenarioType
import com.yapp.app.domain.model.User

object FakeData {
    val defaultUser = User(
        id = "user_ansh",
        name = "Ansh",
        phone = "+91 9876543210"
    )

    val initialScenarios = listOf(
        Scenario(
            type = ScenarioType.Busy,
            text = "Hey! I'm on another call right now. Drop me a text and I'll call you back.",
            voiceId = "voice_en_1",
            language = Language.English,
            updatedAtLabel = "Updated 2h ago"
        ),
        Scenario(
            type = ScenarioType.NoAnswer,
            text = "",
            voiceId = "voice_en_1",
            language = Language.English,
            updatedAtLabel = "Not set yet"
        ),
        Scenario(
            type = ScenarioType.Unreachable,
            text = "",
            voiceId = "voice_en_1",
            language = Language.English,
            updatedAtLabel = "Not set yet"
        )
    )

    val initialForwardingState = ForwardingState(
        isEnabled = true,
        activeTypes = setOf(ScenarioType.Busy),
        lastCheckedLabel = "Last checked just now"
    )

    val forwardingCodes = listOf(
        ForwardingCode(
            type = ScenarioType.Busy,
            code = "*67*+918045681234#",
            description = "Forward when busy"
        ),
        ForwardingCode(
            type = ScenarioType.NoAnswer,
            code = "*61*+918045681234#",
            description = "Forward when unanswered"
        ),
        ForwardingCode(
            type = ScenarioType.Unreachable,
            code = "*62*+918045681234#",
            description = "Forward when unreachable"
        )
    )

    val initialActivityEntries = listOf(
        ActivityEntry("1", "Today, 2:14 PM", ScenarioType.Busy, "+91 98*** **210"),
        ActivityEntry("2", "Today, 11:40 AM", ScenarioType.NoAnswer, "+91 97*** **841"),
        ActivityEntry("3", "Yesterday, 6:52 PM", ScenarioType.Busy, "+91 99*** **104"),
        ActivityEntry("4", "Yesterday, 3:08 PM", ScenarioType.Unreachable, "+91 88*** **539"),
        ActivityEntry("5", "Yesterday, 10:15 AM", ScenarioType.Busy, "+91 91*** **772"),
        ActivityEntry("6", "2 days ago, 8:20 PM", ScenarioType.NoAnswer, "+91 96*** **318"),
        ActivityEntry("7", "2 days ago, 1:05 PM", ScenarioType.Busy, "+91 90*** **664"),
        ActivityEntry("8", "3 days ago, 5:47 PM", ScenarioType.NoAnswer, "+91 94*** **920"),
        ActivityEntry("9", "3 days ago, 12:30 PM", ScenarioType.Busy, "+91 95*** **407"),
        ActivityEntry("10", "4 days ago, 7:12 PM", ScenarioType.Unreachable, "+91 93*** **185"),
        ActivityEntry("11", "4 days ago, 9:55 AM", ScenarioType.Busy, "+91 92*** **603"),
        ActivityEntry("12", "5 days ago, 4:18 PM", ScenarioType.NoAnswer, "+91 89*** **271")
    )

    val initialActivitySummary = ActivitySummary(
        callsGreetedThisMonth = 18,
        entries = initialActivityEntries
    )
}
