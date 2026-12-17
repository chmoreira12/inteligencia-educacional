package com.educationalintelligence.model;

@FunctionalInterface
public interface ModelPort {
    String complete(String prompt);
}
