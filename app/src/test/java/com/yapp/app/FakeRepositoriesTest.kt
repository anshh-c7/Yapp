package com.yapp.app

import com.yapp.app.data.fake.FakeActivityRepository
import com.yapp.app.data.fake.FakeForwardingManager
import com.yapp.app.data.fake.FakeScenarioRepository
import com.yapp.app.data.fake.FakeTestCallRepository
import com.yapp.app.data.fake.FakeVoiceRepository
import com.yapp.app.domain.model.Language
import com.yapp.app.domain.model.Scenario
import com.yapp.app.domain.model.ScenarioType
import com.yapp.app.domain.model.TestCallStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeRepositoriesTest {

    @Test
    fun scenarioRepositorySaveUpdatesList() = runTest {
        val repo = FakeScenarioRepository()
        val updated = Scenario(
            type = ScenarioType.NoAnswer,
            text = "Away right now!",
            voiceId = "voice_en_2",
            language = Language.English,
            updatedAtLabel = "Updated just now"
        )
        val result = repo.save(updated)
        assertTrue(result.isSuccess)
        val current = repo.scenarios().first().first { it.type == ScenarioType.NoAnswer }
        assertEquals("Away right now!", current.text)
    }

    @Test
    fun forwardingManagerEnableAndDisableUpdatesState() = runTest {
        val manager = FakeForwardingManager()
        manager.disableAll()
        assertFalse(manager.state.first().isEnabled)

        manager.enable(setOf(ScenarioType.Busy, ScenarioType.NoAnswer))
        val state = manager.state.first()
        assertTrue(state.isEnabled)
        assertEquals(2, state.activeTypes.size)
        assertEquals(2, manager.codesFor(state.activeTypes).size)
    }

    @Test
    fun activityRepositoryClearEmptiesEntries() = runTest {
        val repo = FakeActivityRepository()
        assertEquals(12, repo.summary().first().entries.size)
        repo.clear()
        val summary = repo.summary().first()
        assertEquals(0, summary.callsGreetedThisMonth)
        assertTrue(summary.entries.isEmpty())
    }

    @Test
    fun voiceRepositoryReturnsThreeEnglishAndThreeHindiVoices() = runTest {
        val repo = FakeVoiceRepository()
        assertEquals(3, repo.voices(Language.English).first().size)
        assertEquals(3, repo.voices(Language.Hindi).first().size)
        assertEquals(6, repo.voices(Language.Hinglish).first().size)
    }

    @Test
    fun testCallRepositoryEmitsSuccessAndFailureFlows() = runTest {
        val repo = FakeTestCallRepository()
        val success = repo.start(simulateFailure = false).toList()
        assertEquals(
            listOf(TestCallStatus.Waiting, TestCallStatus.Received, TestCallStatus.Played),
            success
        )

        val failure = repo.start(simulateFailure = true).toList()
        assertTrue(failure.first() is TestCallStatus.Waiting)
        assertTrue(failure.last() is TestCallStatus.Failed)
    }
}
