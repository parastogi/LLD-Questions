package org.lld.flight.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
@AllArgsConstructor
public class Flight {
    private String no;
    private  String airline;
    private String from;
    private String to;
    private int departDate;
    private double departTime;
    private double arrivalTime;
    private Map<String, FareType> fareTypeById;



}
