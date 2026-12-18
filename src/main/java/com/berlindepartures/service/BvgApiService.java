package com.berlindepartures.service;

import com.berlindepartures.model.Departure;
import com.berlindepartures.model.Station;
import com.berlindepartures.model.TransportMode;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

public class BvgApiService implements DepartureService {

    private static final String BASE_URL = "https://v6.bvg.transport.rest";

    private final HttpClient client = HttpClient.newHttpClient();
    private final JsonMapper mapper = JsonMapper.builder().build();

    @Override
    public List<Station> searchStations(String query) throws IOException, InterruptedException {
        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
        String url = BASE_URL + "/locations?query=" + encodedQuery
                + "&results=5&fuzzy=false&addresses=false&poi=false";
        JsonNode root = fetchJson(url);

        List<Station> stations = new ArrayList<>();
        String lowerQuery = query.toLowerCase();
        for (JsonNode node : root) {
            String type = textOrNull(node.path("type"));
            String id = textOrNull(node.path("id"));
            String name = textOrNull(node.path("name"));
            if (("stop".equals(type) || "station".equals(type)) && id != null && name != null
                    && name.toLowerCase().contains(lowerQuery)) {
                stations.add(new Station(id, name));
            }
        }
        return stations;
    }

    @Override
    public List<Departure> getDepartures(String stopId, int minutes) throws IOException, InterruptedException {
        String url = BASE_URL + "/stops/" + stopId + "/departures?duration=" + minutes;
        JsonNode root = fetchJson(url);

        List<Departure> departures = new ArrayList<>();
        for (JsonNode node : root.path("departures")) {
            Departure departure = toDeparture(node);
            if (departure != null) {
                departures.add(departure);
            }
        }
        return departures;
    }

    private JsonNode fetchJson(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("BVG API returned status " + response.statusCode());
        }
        return mapper.readTree(response.body());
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