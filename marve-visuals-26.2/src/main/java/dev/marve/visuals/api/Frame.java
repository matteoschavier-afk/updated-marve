package dev.marve.visuals.api;

import java.util.List;

public record Frame(double camX, double camY, double camZ, float yaw, float pitch, float partial, boolean thirdPerson, List<PlayerView> players) {
}
