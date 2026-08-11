package com.example.qltaxi.trip.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.qltaxi.dto.Response.OSRMResponse;

@Service
public class OSRMService {

    @Autowired
    private RestTemplate restTemplate;

    public OSRMResponse.Route getRoute(double lat1, double lon1, double lat2, double lon2) {

        String url = String.format(
            "https://router.project-osrm.org/route/v1/driving/%f,%f;%f,%f?overview=full&geometries=polyline",
            lon1, lat1, lon2, lat2
        );

        OSRMResponse res = restTemplate.getForObject(url, OSRMResponse.class);

        if (res == null || res.routes == null || res.routes.isEmpty()) {
            throw new RuntimeException("Không lấy được route");
        }

        return res.routes.get(0);
    }
}
