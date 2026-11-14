package de.michiruf.allayfollowalways.config;

/**
 * @author Michael Ruf
 * @since 2022-12-02
 */
public class Config {

    public double rangeFactor = 1.0;
    public float movementSpeedFactor = 1f;

    /*
     * Teleportation section
     */
    public boolean teleportEnabled = true;
    public float teleportDistance = 65f;
    public boolean considerEntityTeleportationCooldown = false;
    public boolean teleportWhenDancing = true;
    public boolean avoidTeleportingIntoWater = true;
    public boolean avoidTeleportingIntoLava = true;
    public boolean avoidTeleportingIntoWalls = true;
    public boolean keepNoteblockInHearingRange = true;
    public double noteblockHearingRange = 16;

    /*
     * Leash section
     */
    public LeashMode playerLeashMode = LeashMode.NONE;
    public LeashMode generalLeashMode = LeashMode.DIRECTIONAL_SLOW_DOWN;
    public double leashSlowDownDistanceStart = 6;
    public double leashSlowDownDistanceEnd = 8;
    public float leashSlowDownDegree = 90;

    /*
     * Logging section
     */
    public LogLevel logMod = LogLevel.INFO;
    public LogLevel logTeleport = LogLevel.OFF;
    public LogLevel logLeash = LogLevel.OFF;
}
