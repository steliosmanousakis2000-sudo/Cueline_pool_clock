package com.example.voice

enum class VoiceCommand(val displayLabel: String) {
    START("START"),
    PAUSE("PAUSE"),
    NEXT_SHOT("NEXT SHOT"),
    EXTENSION("EXTENSION"),
    BREAK_PUSH("BREAK / PUSH"),
    SWITCH_TURN("SWITCH TURN"),
    NEW_RACK("NEW RACK")
}

object VoiceCommandParser {

    private data class CommandRule(
        val command: VoiceCommand,
        val regex: Regex
    )

    private val orderedRules = listOf(
        CommandRule(VoiceCommand.NEW_RACK, Regex("""\b(new rack|rack)\b""")),
        CommandRule(VoiceCommand.BREAK_PUSH, Regex("""\b(push out|pushout|break|push)\b""")),
        CommandRule(VoiceCommand.SWITCH_TURN, Regex("""\b(switch turn|switch|turn)\b""")),
        CommandRule(VoiceCommand.NEXT_SHOT, Regex("""\b(next shot|reset|next|shot)\b""")),
        CommandRule(VoiceCommand.EXTENSION, Regex("""\b(extension|extend|time)\b""")),
        CommandRule(VoiceCommand.PAUSE, Regex("""\b(pause|stop|hold)\b""")),
        CommandRule(VoiceCommand.START, Regex("""\b(start|go|play)\b"""))
    )

    fun parse(transcript: String, arenaNoiseSuppression: Boolean = true): VoiceCommand? {
        val cleaned = transcript
            .lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (cleaned.isEmpty()) return null

        if (arenaNoiseSuppression) {
            val words = cleaned.split(" ")
            if (words.size > 4) return null
        }

        for (rule in orderedRules) {
            if (rule.regex.containsMatchIn(cleaned)) {
                return rule.command
            }
        }
        return null
    }
}
