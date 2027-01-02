package com.blbulyandavbulyan.larm.exercise;

import java.util.UUID;

import lombok.Builder;

/**
 * How far the user got with one sub-item of the session.
 */
@Builder
public record SubItemProgressResource(UUID contentSubItemId, boolean answeredCorrectly, int attemptsLeft) {
}
