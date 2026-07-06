package org.lld.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
@AllArgsConstructor
public class Restaurant {
    private String id;
    private Integer capacity;
    private Map<String, Float> menuPriceMapper;
    private  int openCapacity;
}
