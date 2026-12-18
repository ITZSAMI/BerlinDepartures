package com.berlindepartures.service;

import com.berlindepartures.model.Departure;
import com.berlindepartures.model.Station;

import java.io.IOException;
import java.util.List;

public interface DepartureService {

    List<Station> searchStations(String query) throws IOException, InterruptedException;

    List<Departure> getDepartures(String stopId, int minutes) throws IOException, InterruptedException;
}