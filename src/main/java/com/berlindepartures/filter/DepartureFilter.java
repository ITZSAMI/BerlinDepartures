package com.berlindepartures.filter;

import com.berlindepartures.model.Departure;

public interface DepartureFilter {

    boolean matches(Departure departure);
}