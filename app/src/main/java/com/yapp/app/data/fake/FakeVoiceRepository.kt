package com.yapp.app.data.fake

import com.yapp.app.domain.model.Language
import com.yapp.app.domain.model.Voice
import com.yapp.app.domain.repository.VoiceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeVoiceRepository @Inject constructor() : VoiceRepository {

    override fun voices(language: Language): Flow<List<Voice>> {
        val list = when (language) {
            Language.English -> englishVoices
            Language.Hindi -> hindiVoices
            Language.Hinglish -> englishVoices + hindiVoices
        }
        return flowOf(list)
    }

    companion object {
        val englishVoices = listOf(
            Voice(
                id = "voice_en_1",
                name = "Riya",
                description = "Warm and upbeat, sounds like a friendly coworker.",
                language = Language.English,
                sampleLine = "Hey! I'm on another call right now, leave a quick text."
            ),
            Voice(
                id = "voice_en_2",
                name = "Kabir",
                description = "Calm and clear, great for work calls.",
                language = Language.English,
                sampleLine = "Sorry I missed you. Send me a message and I will get back soon."
            ),
            Voice(
                id = "voice_en_3",
                name = "Mira",
                description = "Crisp and energetic, short and sweet.",
                language = Language.English,
                sampleLine = "Can't pick up right now! Text me what's up."
            )
        )

        val hindiVoices = listOf(
            Voice(
                id = "voice_hi_1",
                name = "Aarav",
                description = "Friendly and natural Hindi tone.",
                language = Language.Hindi,
                sampleLine = "Namaste! Abhi call nahi utha pa raha hoon, message bhej dijiye."
            ),
            Voice(
                id = "voice_hi_2",
                name = "Ananya",
                description = "Polite and warm, ideal for family and work.",
                language = Language.Hindi,
                sampleLine = "Abhi main busy hoon, thodi der mein call back karti hoon."
            ),
            Voice(
                id = "voice_hi_3",
                name = "Dev",
                description = "Relaxed Hinglish vibe for everyday calls.",
                language = Language.Hindi,
                sampleLine = "Hey! Abhi network issue hai, WhatsApp ya text kar do."
            )
        )

        val allVoices = englishVoices + hindiVoices
    }
}
