package com.blbulyandavbulyan.larm.exercise;

import java.util.UUID;

import lombok.Builder;

@Builder
public record AttemptCommand(UUID contentSubItemId, boolean usedHint, Answer answer) {
}
