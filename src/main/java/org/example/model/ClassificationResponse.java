package org.example.model;

import lombok.Data;

@Data
public class ClassificationResponse {

    private String match;
    private double confidence;
}