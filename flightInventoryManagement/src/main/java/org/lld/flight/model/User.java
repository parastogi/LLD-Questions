package org.lld.flight.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
public class User {
    private String id;
    private String name;
    private double fund;
}