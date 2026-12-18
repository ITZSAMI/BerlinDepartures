# Berlin Departures

**Author:** Sami Albaroudi

Berlin Departures is a Java console application that shows live public transport departures for stations in Berlin. The user searches for a station, chooses a transport type, and gets a departure board for the next 15 minutes, including the current delay of each departure. The data comes from the BVG's real-time API.

The project was developed as the individual assignment for **B202 Advanced Programming** at Gisma University of Applied Sciences, with the aim of applying object-oriented programming principles to a real-world problem.

**Video demonstration:** (https://drive.google.com/file/d/1U860_Y85UsXN84-33WFQyEhx_GyK1LON/view?usp=sharing)

## Features

- **Station search:** the user enters a station name, such as "Alexanderplatz", and selects the correct stop from a list of matches.
- **Live departure board:** shows departures for the next 15 minutes with the line, direction, time until departure, and delay status ("on time", "+2 min late", "1 min early" or "no live data").
- **Filtering:** departures can be limited to U-Bahn, S-Bahn, tram or bus.
- **Error handling:** invalid menu input, unknown stations and a lost internet connection are reported with clear messages, and the app returns to the main menu instead of crashing.

Example output:

```
Departures from S+U Alexanderplatz Bhf (Berlin) (next 15 min):
[U] U8     Wittenau                                 now        +11 min late
[U] U5     Hauptbahnhof                             now        +3 min late
[U] U2     Theodor-Heuss-Platz                      in 1 min   +6 min late
[U] U8     Hermannstraße                            in 4 min   on time
```

## Requirements

- Java 21 or newer
- An internet connection

## How to run

Open the project folder in IntelliJ IDEA and wait for Maven to download the dependencies. Then run `Main` in `src/main/java/com/berlindepartures`. The app runs in the Run panel, where the menu choices are entered.

## Project structure

The code is divided into packages, and each class has a single responsibility:

```
src/main/java/com/berlindepartures/
├── Main.java                  Creates the objects and starts the app
├── model/                     Data classes
│   ├── Departure.java
│   ├── Station.java
│   ├── TransportMode.java     Abstract parent class
│   └── UBahn.java, SBahn.java, Tram.java, Bus.java
├── service/                   Communication with the BVG API
│   ├── DepartureService.java  Interface
│   └── BvgApiService.java
├── filter/                    Selection of departures to display
│   ├── DepartureFilter.java   Interface
│   ├── AllFilter.java
│   └── ModeFilter.java
└── ui/
    └── ConsoleApp.java        Menu, user input and departure board
```

## OOP principles

- **Encapsulation:** `Departure` and `Station` store their data in private, final fields that can only be read through getters, so loaded data cannot be changed by other classes.
- **Inheritance:** `UBahn`, `SBahn`, `Tram` and `Bus` extend the abstract class `TransportMode`. They inherit the shared `label()` method and only define what is specific to each type.
- **Abstraction:** `TransportMode` is abstract, and `DepartureService` and `DepartureFilter` are interfaces. Other classes depend only on what these types can do, not on how they do it.
- **Polymorphism:** `ConsoleApp` works with any `DepartureFilter` and any `DepartureService`. Selecting a different filter passes a different object to the same code that prints the board.

## Data source

Live data is retrieved from the public BVG REST API (https://v6.bvg.transport.rest). JSON responses are parsed with [Jackson](https://github.com/FasterXML/jackson) 3, which is managed through Maven.

## Known limitations

- Only city transport is included (U-Bahn, S-Bahn, tram and bus). Regional trains (RE/RB), long-distance trains (IC/ICE) and ferries are excluded by design.
- Departures are listed in the order returned by the API, which is based on planned times, so delayed departures may appear slightly out of order.
- Station search requires the entered text to appear in the station name, so "Hermannstrasse" does not match "Hermannstraße".
- The BVG API is a free, community-run service and may occasionally be unavailable. In that case, the app shows an error message and the user can try again.