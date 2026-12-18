package com.berlindepartures.model;

import java.time.OffsetDateTime;

public class Departure {

    private final String lineName;
    private final TransportMode mode;
    private final String direction;
    private final OffsetDateTime departureTime;
    private final Integer delaySeconds;
    private final String platform;

    public Departure(String lineName, TransportMode mode, String direction,
                     OffsetDateTime departureTime, Integer delaySeconds, String platform) {
        this.lineName = lineName;
        this.mode = mode;
        this.direction = direction;
        this.departureTime = departureTime;
        this.delaySeconds = delaySeconds;
        this.platform = platform;
    }

    public String getLineName() {
        return lineName;
    }

    public TransportMode getMode() {
        return mode;
    }

    public String getDirection() {
        return direction;
    }

    public OffsetDateTime getDepartureTime() {
        return departureTime;
    }

    public String getPlatform() {
        return platform;
    }

    public boolean hasDelayInfo() {
        return delaySeconds != null;
    }

    public int getDelayMinutes() {
        if (delaySeconds == null) {
            return 0;
        }
        return delaySeconds / 60;
    }
}