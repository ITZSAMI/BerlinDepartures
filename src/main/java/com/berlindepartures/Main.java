package com.berlindepartures;

import com.berlindepartures.filter.DepartureFilter;
import com.berlindepartures.filter.ModeFilter;
import com.berlindepartures.model.Departure;
import com.berlindepartures.service.BvgApiService;
import com.berlindepartures.service.DepartureService;

import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        // S+U Alexanderplatz has the BVG stop ID 900100003
        DepartureService api = new BvgApiService();
        List<Departure> departures = api.getDepartures("900100003", 10);

        DepartureFilter filter = new ModeFilter("U");

        for (Departure d : departures) {
            if (filter.matches(d)) {
                System.out.println(d.getMode().label(d.getLineName()) + " to " + d.getDirection()
                        + " | delay: " + d.getDelayMinutes() + " min");
            }
        }
    }
}