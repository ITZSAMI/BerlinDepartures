package com.berlindepartures;

import com.berlindepartures.service.BvgApiService;
import com.berlindepartures.service.DepartureService;
import com.berlindepartures.ui.ConsoleApp;

public class Main {
    public static void main(String[] args) {
        DepartureService service = new BvgApiService();
        ConsoleApp app = new ConsoleApp(service);
        app.run();
    }
}