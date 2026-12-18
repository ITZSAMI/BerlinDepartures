package com.berlindepartures.ui;

import com.berlindepartures.filter.AllFilter;
import com.berlindepartures.filter.DepartureFilter;
import com.berlindepartures.filter.ModeFilter;
import com.berlindepartures.model.Departure;
import com.berlindepartures.model.Station;
import com.berlindepartures.service.DepartureService;

import java.io.IOException;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Scanner;

public class ConsoleApp {

    private static final int MINUTES_AHEAD = 15;

    private final DepartureService service;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleApp(DepartureService service) {
        this.service = service;
    }

    public void run() {
        System.out.println("=== Berlin Departures ===");
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1. Show departures for a station");
            System.out.println("2. Exit");
            int choice = readNumber("Choose an option: ", 1, 2);
            if (choice == 1) {
                showDepartures();
            } else {
                running = false;
            }
        }
        System.out.println("Goodbye!");
    }

    private void showDepartures() {
        System.out.print("Enter a station name: ");
        String query = scanner.nextLine().trim();
        if (query.isEmpty()) {
            System.out.println("The station name cannot be empty.");
            return;
        }

        try {
            List<Station> stations = service.searchStations(query);
            if (stations.isEmpty()) {
                System.out.println("No station found for \"" + query + "\".");
                return;
            }
            Station station = chooseStation(stations);
            DepartureFilter filter = chooseFilter();
            List<Departure> departures = service.getDepartures(station.getId(), MINUTES_AHEAD);
            printBoard(station, departures, filter);
        } catch (IOException e) {
            System.out.println("Could not reach the BVG service.");
            if (e.getMessage() != null) {
                System.out.println("Details: " + e.getMessage());
            }
            System.out.println("Please check your internet connection and try again.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("The request was interrupted.");
        }
    }

    private Station chooseStation(List<Station> stations) {
        System.out.println();
        System.out.println("Stations found:");
        for (int i = 0; i < stations.size(); i++) {
            System.out.println((i + 1) + ". " + stations.get(i).getName());
        }
        int choice = readNumber("Choose a station: ", 1, stations.size());
        return stations.get(choice - 1);
    }

    private DepartureFilter chooseFilter() {
        System.out.println();
        System.out.println("Filter by transport type:");
        System.out.println("1. All");
        System.out.println("2. U-Bahn");
        System.out.println("3. S-Bahn");
        System.out.println("4. Tram");
        System.out.println("5. Bus");
        int choice = readNumber("Choose a filter: ", 1, 5);
        if (choice == 2) {
            return new ModeFilter("U");
        } else if (choice == 3) {
            return new ModeFilter("S");
        } else if (choice == 4) {
            return new ModeFilter("T");
        } else if (choice == 5) {
            return new ModeFilter("B");
        } else {
            return new AllFilter();
        }
    }

    private void printBoard(Station station, List<Departure> departures, DepartureFilter filter) {
        System.out.println();
        System.out.println("Departures from " + station.getName() + " (next " + MINUTES_AHEAD + " min):");
        int shown = 0;
        for (Departure d : departures) {
            if (filter.matches(d)) {
                printDeparture(d);
                shown++;
            }
        }
        if (shown == 0) {
            System.out.println("No departures found for this filter.");
        }
    }

    private void printDeparture(Departure d) {
        long minutes = Duration.between(OffsetDateTime.now(), d.getDepartureTime()).toMinutes();
        String when;
        if (minutes <= 0) {
            when = "now";
        } else {
            when = "in " + minutes + " min";
        }
        System.out.printf("%-10s %-40s %-10s %s%n",
                d.getMode().label(d.getLineName()), d.getDirection(), when, delayText(d));
    }

    private String delayText(Departure d) {
        if (!d.hasDelayInfo()) {
            return "no live data";
        }
        int delay = d.getDelayMinutes();
        if (delay > 0) {
            return "+" + delay + " min late";
        } else if (delay < 0) {
            return Math.abs(delay) + " min early";
        } else {
            return "on time";
        }
    }

    private int readNumber(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int number = Integer.parseInt(input);
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // not a number: fall through to the message below
            }
            System.out.println("Please enter a number between " + min + " and " + max + ".");
        }
    }
}