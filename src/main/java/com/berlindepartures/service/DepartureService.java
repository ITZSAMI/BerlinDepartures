package com.berlindepartures.service;

import com.berlindepartures.model.Departure;

import java.io.IOException;
import java.util.List;

public interface DepartureService {

    List<Departure> getDepartures(String stopId, int minutes) throws IOException, InterruptedException;
}
