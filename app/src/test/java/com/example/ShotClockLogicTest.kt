package com.example

import com.example.data.ShotClockSettings
import com.example.voice.VoiceCommand
import com.example.voice.VoiceCommandParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShotClockLogicTest {

    @Test
    fun `voice command parser recognizes all tournament keywords`() {
        assertEquals(VoiceCommand.START, VoiceCommandParser.parse("Start"))
        assertEquals(VoiceCommand.START, VoiceCommandParser.parse("go"))
        assertEquals(VoiceCommand.START, VoiceCommandParser.parse("play"))

        assertEquals(VoiceCommand.PAUSE, VoiceCommandParser.parse("Pause"))
        assertEquals(VoiceCommand.PAUSE, VoiceCommandParser.parse("stop"))
        assertEquals(VoiceCommand.PAUSE, VoiceCommandParser.parse("hold"))

        assertEquals(VoiceCommand.NEXT_SHOT, VoiceCommandParser.parse("reset"))
        assertEquals(VoiceCommand.NEXT_SHOT, VoiceCommandParser.parse("next"))
        assertEquals(VoiceCommand.NEXT_SHOT, VoiceCommandParser.parse("shot"))

        assertEquals(VoiceCommand.EXTENSION, VoiceCommandParser.parse("extension"))
        assertEquals(VoiceCommand.EXTENSION, VoiceCommandParser.parse("time"))

        assertEquals(VoiceCommand.BREAK_PUSH, VoiceCommandParser.parse("break"))
        assertEquals(VoiceCommand.BREAK_PUSH, VoiceCommandParser.parse("push"))
        assertEquals(VoiceCommand.BREAK_PUSH, VoiceCommandParser.parse("push out"))

        assertEquals(VoiceCommand.SWITCH_TURN, VoiceCommandParser.parse("switch"))
        assertEquals(VoiceCommand.SWITCH_TURN, VoiceCommandParser.parse("turn"))

        assertEquals(VoiceCommand.NEW_RACK, VoiceCommandParser.parse("new rack"))
        assertEquals(VoiceCommand.NEW_RACK, VoiceCommandParser.parse("rack"))
    }

    @Test
    fun `arena noise suppression filters long conversational chatter`() {
        assertNull(
            VoiceCommandParser.parse(
                "Hey man should we start another round after this",
                arenaNoiseSuppression = true
            )
        )
        assertEquals(
            VoiceCommand.START,
            VoiceCommandParser.parse(
                "Hey man should we start another round after this",
                arenaNoiseSuppression = false
            )
        )
    }

    @Test
    fun `duration clamping enforces 5 to 300 seconds`() {
        assertEquals(5, ShotClockSettings.clampDuration(1))
        assertEquals(30, ShotClockSettings.clampDuration(30))
        assertEquals(300, ShotClockSettings.clampDuration(600))
    }
}
