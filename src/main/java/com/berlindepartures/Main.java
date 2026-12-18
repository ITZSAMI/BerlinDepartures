package com.berlindepartures;

import com.berlindepartures.model.Departure;
import com.berlindepartures.service.BvgApiService;

import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        // S+U Alexanderplatz has the BVG stop ID 900100003
        BvgApiService api = new BvgApiService();
        List<Departure> departures = api.getDepartures("900100003", 10);

        for (Departure d : departures) {
            System.out.println(d.getMode().label(d.getLineName()) + " to " + d.getDirection()
                    + " | delay: " + d.getDelayMinutes() + " min");
        }
    }
}
