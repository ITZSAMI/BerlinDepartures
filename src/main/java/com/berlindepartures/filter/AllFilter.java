package com.berlindepartures.filter;

import com.berlindepartures.model.Departure;

public class AllFilter implements DepartureFilter {

    @Override
    public boolean matches(Departure departure) {
        return true;
    }
}