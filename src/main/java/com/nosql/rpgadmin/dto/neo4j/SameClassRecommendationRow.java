package com.nosql.rpgadmin.dto.neo4j;

public interface SameClassRecommendationRow {
    String getPlayerId();
    String getCharacterName();
    java.util.List<String> getSharedClasses();
    Long getSharedClassCount();
}
