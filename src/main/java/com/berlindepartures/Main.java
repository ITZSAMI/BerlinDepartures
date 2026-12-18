package com.berlindepartures;

import com.berlindepartures.filter.DepartureFilter;
import com.berlindepartures.filter.ModeFilter;
import com.berlindepartures.model.Departure;
import com.berlindepartures.model.Station;
import com.berlindepartures.service.BvgApiService;
import com.berlindepartures.service.DepartureService;

import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        DepartureService api = new BvgApiService();

        List<Station> stations = api.searchStations("Alexanderplatz");
        for (Station s : stations) {
            System.out.println("Found: " + s.getName() + " (" + s.getId() + ")");
        }
        if (stations.isEmpty()) {
            System.out.println("No station found.");
            return;
        }

        Station station = stations.get(0);
        List<Departure> departures = api.getDepartures(station.getId(), 10);

        DepartureFilter filter = new ModeFilter("U");

        for (Departure d : departures) {
            if (filter.matches(d)) {
                System.out.println(d.getMode().label(d.getLineName()) + " to " + d.getDirection()
                        + " | delay: " + d.getDelayMinutes() + " min");
            }
        }
    }
}