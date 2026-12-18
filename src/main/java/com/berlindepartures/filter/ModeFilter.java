package com.berlindepartures.filter;

import com.berlindepartures.model.Departure;

public class ModeFilter implements DepartureFilter {

    private final String symbol;

    public ModeFilter(String symbol) {
        this.symbol = symbol;
    }

    @Override
    public boolean matches(Departure departure) {
        return departure.getMode().getSymbol().equals(symbol);
    }
}