package com.berlindepartures.service;

import com.berlindepartures.model.Departure;
import com.berlindepartures.model.TransportMode;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

public class BvgApiService implements DepartureService {

    private static final String BASE_URL = "https://v6.bvg.transport.rest";

    private final HttpClient client = HttpClient.newHttpClient();
    private final JsonMapper mapper = JsonMapper.builder().build();

    @Override
    public List<Departure> getDepartures(String stopId, int minutes) throws IOException, InterruptedException {
        String url = BASE_URL + "/stops/" + stopId + "/departures?duration=" + minutes;
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        JsonNode root = mapper.readTree(response.body());
        List<Departure> departures = new ArrayList<>();
        for (JsonNode node : root.path("departures")) {
            Departure departure = toDeparture(node);
            if (departure != null) {
                departures.add(departure);
            }
        }
        return departures;
    }

    private Departure toDeparture(JsonNode node) {
        TransportMode mode = TransportMode.fromProduct(textOrNull(node.path("line").path("product")));
        if (mode == null) {
            return null;
        }

        String lineName = textOrNull(node.path("line").path("name"));
        String direction = textOrNull(node.path("direction"));

        String time = textOrNull(node.path("when"));
        if (time == null) {
            time = textOrNull(node.path("plannedWhen"));
        }
        OffsetDateTime departureTime = OffsetDateTime.parse(time);

        JsonNode delayNode = node.path("delay");
        Integer delaySeconds;
        if (delayNode.isNumber()) {
            delaySeconds = delayNode.asInt();
        } else {
            delaySeconds = null;
        }

        String platform = textOrNull(node.path("platform"));

        return new Departure(lineName, mode, direction, departureTime, delaySeconds, platform);
    }

    private String textOrNull(JsonNode node) {
        if (node.isNull() || node.isMissingNode()) {
            return null;
        }
        return node.asString();
    }
}