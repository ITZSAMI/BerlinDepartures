package com.berlindepartures.model;

public class Bus extends TransportMode{

    @Override
    public String getName() {
        return "Bus";
    }

    @Override
    public String getSymbol() {
        return "B";
    }
}
