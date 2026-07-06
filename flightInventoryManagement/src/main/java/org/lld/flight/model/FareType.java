package org.lld.flight.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
public class FareType {
    private String id;
    private double price;
    private Map<String, Seat> seats = new LinkedHashMap<>();


}
