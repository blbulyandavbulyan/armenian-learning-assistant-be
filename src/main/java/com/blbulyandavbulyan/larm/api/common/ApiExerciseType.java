package com.blbulyandavbulyan.larm.api.common;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
        name = "ExerciseType",
        enumAsRef = true,
        description =
                """
                How the user practises:
                * `DICTATION` - the user listens to audio and types what they hear
                """)
public enum ApiExerciseType {
    DICTATION
}
