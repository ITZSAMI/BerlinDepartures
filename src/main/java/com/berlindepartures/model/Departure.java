package com.berlindepartures.model;

import java.time.OffsetDateTime;

public class Departure {
    private final String lineName;
    private final String product;
    private final String direction;
    private final OffsetDateTime departureTime;
    private final Integer delaySeconds;
    private final String platform;

    public Departure(String lineName, String product, String direction, OffsetDateTime departureTime, Integer delaySeconds, String platform) {

        this.lineName = lineName;
        this.product = product;
        this.direction = direction;
        this.departureTime = departureTime;
        this.delaySeconds = delaySeconds;
        this.platform = platform;
    }

    public String getLineName() {
        return lineName;
    }

    public String getProduct() {
        return product;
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


