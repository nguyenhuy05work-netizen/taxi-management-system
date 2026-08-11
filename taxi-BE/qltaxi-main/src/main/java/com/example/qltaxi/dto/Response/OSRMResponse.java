package com.example.qltaxi.dto.Response;

import java.util.List;

public class OSRMResponse {
    public List<Route> routes;

    public static class Route {
        public double distance;
        public double duration;
        public String geometry;
    }
}
