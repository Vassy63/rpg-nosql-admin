package com.nosql.rpgadmin.service.impl;

import com.nosql.rpgadmin.domain.mongodb.ClassNhanVat;
import com.nosql.rpgadmin.domain.mongodb.NhanVat;
import com.nosql.rpgadmin.domain.neo4j.ClassNode;
import com.nosql.rpgadmin.domain.neo4j.GuildNode;
import com.nosql.rpgadmin.domain.neo4j.PlayerNode;
import com.nosql.rpgadmin.dto.RecommendationDto;
import com.nosql.rpgadmin.repository.mongodb.ClassNhanVatRepository;
import com.nosql.rpgadmin.repository.mongodb.NhanVatRepository;
import com.nosql.rpgadmin.repository.neo4j.ClassNodeRepository;
import com.nosql.rpgadmin.repository.neo4j.GuildNodeRepository;
import com.nosql.rpgadmin.repository.neo4j.PlayerNodeRepository;
import com.nosql.rpgadmin.service.port.RecommendationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Profile("docker")
public class RecommendationServiceImpl implements RecommendationService {

    private final PlayerNodeRepository playerNodeRepository;
    private final ClassNodeRepository classNodeRepository;
    private final GuildNodeRepository guildNodeRepository;
    private final NhanVatRepository nhanVatRepository;
    private final ClassNhanVatRepository classNhanVatRepository;

    @Autowired
    public RecommendationServiceImpl(PlayerNodeRepository playerNodeRepository,
                                       ClassNodeRepository classNodeRepository,
                                       GuildNodeRepository guildNodeRepository,
                                       @Autowired(required = false) NhanVatRepository nhanVatRepository,
                                       @Autowired(required = false) ClassNhanVatRepository classNhanVatRepository) {
        this.playerNodeRepository = playerNodeRepository;
        this.classNodeRepository = classNodeRepository;
        this.guildNodeRepository = guildNodeRepository;
        this.nhanVatRepository = nhanVatRepository;
        this.classNhanVatRepository = classNhanVatRepository;
    }

    /**
     * Đồng bộ dữ liệu NhanVat và ClassNhanVat từ MongoDB sang Neo4j.
     */
    public synchronized void syncMongoToNeo4j() {
        if (!isDatabaseAvailable()) {
            log.warn("Neo4j database is not available. Skipping sync.");
            return;
        }

        try {
            log.info("Starting sync from MongoDB to Neo4j...");

            Map<String, ClassNode> classMap = new HashMap<>();
            if (classNhanVatRepository != null) {
                List<ClassNhanVat> mongoClasses = classNhanVatRepository.findAll();
                for (ClassNhanVat cnv : mongoClasses) {
                    ClassNode cNode = ClassNode.builder()
                            .classId(cnv.getMaClass())
                            .className(cnv.getTenClass() != null ? cnv.getTenClass() : cnv.getMaClass())
                            .description(cnv.getMoTa())
                            .build();
                    ClassNode saved = classNodeRepository.save(cNode);
                    classMap.put(cnv.getMaClass(), saved);
                }
            }

            if (nhanVatRepository != null) {
                List<NhanVat> mongoPlayers = nhanVatRepository.findAll();
                for (NhanVat nv : mongoPlayers) {
                    String maClass = nv.getMaClass();
                    ClassNode cNode = classMap.get(maClass);
                    if (cNode == null && maClass != null) {
                        cNode = ClassNode.builder()
                                .classId(maClass)
                                .className(maClass)
                                .build();
                        cNode = classNodeRepository.save(cNode);
                        classMap.put(maClass, cNode);
                    }

                    PlayerNode pNode = playerNodeRepository.findByPlayerId(nv.getMaNhanVat())
                            .orElse(PlayerNode.builder()
                                    .playerId(nv.getMaNhanVat())
                                    .build());

                    pNode.setPlayerName(nv.getTenNhanVat() != null ? nv.getTenNhanVat() : nv.getMaNhanVat());
                    pNode.setLevel(nv.getLevel() != null ? nv.getLevel() : 1);
                    pNode.setMaClass(maClass);
                    pNode.setCharacterClass(cNode);

                    playerNodeRepository.save(pNode);
                }
            }

            log.info("Successfully synced MongoDB data to Neo4j!");
        } catch (Exception e) {
            log.error("Failed to sync MongoDB data to Neo4j: {}", e.getMessage(), e);
        }
    }

    @Override
    public List<RecommendationDto> recommendFriends(String playerId) {
        if (!isDatabaseAvailable()) {
            return Collections.emptyList();
        }

        if (playerNodeRepository.count() == 0) {
            syncMongoToNeo4j();
        }

        Optional<PlayerNode> meOpt = playerNodeRepository.findByPlayerId(playerId);
        if (meOpt.isEmpty()) {
            syncMongoToNeo4j();
            meOpt = playerNodeRepository.findByPlayerId(playerId);
            if (meOpt.isEmpty()) {
                return Collections.emptyList();
            }
        }

        PlayerNode me = meOpt.get();
        int myLevel = me.getLevel() != null ? me.getLevel() : 1;

        List<PlayerNode> rawRecommendations = playerNodeRepository.findRecommendationsForPlayer(playerId, 10);
        if (rawRecommendations.isEmpty()) {
            rawRecommendations = playerNodeRepository.findRecommendationsIgnoringFriends(playerId, 10);
        }

        return rawRecommendations.stream()
                .map(p -> {
                    int otherLevel = p.getLevel() != null ? p.getLevel() : 1;
                    int levelDiff = Math.abs(myLevel - otherLevel);
                    double similarityScore = Math.max(1.0, 10.0 - levelDiff);

                    String className = p.getCharacterClass() != null
                            ? p.getCharacterClass().getClassName()
                            : (p.getMaClass() != null ? p.getMaClass() : "N/A");

                    return RecommendationDto.builder()
                            .targetId(p.getPlayerId())
                            .targetName(p.getPlayerName())
                            .className(className)
                            .score(similarityScore)
                            .reason("Cùng class " + className + " (Level " + otherLevel + ")")
                            .type("PLAYER")
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<RecommendationDto> recommendGuilds(String playerId) {
        if (!isDatabaseAvailable()) {
            return Collections.emptyList();
        }

        if (playerNodeRepository.count() == 0) {
            syncMongoToNeo4j();
        }

        Optional<PlayerNode> meOpt = playerNodeRepository.findByPlayerId(playerId);
        if (meOpt.isEmpty()) {
            syncMongoToNeo4j();
            meOpt = playerNodeRepository.findByPlayerId(playerId);
            if (meOpt.isEmpty()) {
                return Collections.emptyList();
            }
        }

        PlayerNode me = meOpt.get();
        String myClassName = me.getCharacterClass() != null
                ? me.getCharacterClass().getClassName()
                : (me.getMaClass() != null ? me.getMaClass() : "N/A");

        // Truy vấn Cypher: tìm các guild có thành viên cùng Class
        List<GuildNode> guildNodes = guildNodeRepository.findGuildRecommendationsByClass(playerId, 10);

        return guildNodes.stream()
                .map(g -> {
                    // Đếm số thành viên cùng class trong guild này
                    int sameClassCount = 0;
                    try {
                        sameClassCount = playerNodeRepository.countSameClassMembersInGuild(playerId, g.getGuildId());
                    } catch (Exception e) {
                        log.warn("Không thể đếm thành viên cùng class trong guild {}: {}", g.getGuildId(), e.getMessage());
                    }

                    // Điểm phù hợp dựa trên số thành viên cùng class (tối đa 10)
                    double score = Math.min(10.0, sameClassCount * 2.0);
                    if (score < 1.0) score = 1.0;

                    String guildName = g.getGuildName() != null ? g.getGuildName() : g.getGuildId();

                    return RecommendationDto.builder()
                            .targetId(g.getGuildId())
                            .targetName(guildName)
                            .className(myClassName)
                            .score(score)
                            .reason("Guild có " + sameClassCount + " thành viên cùng class " + myClassName)
                            .type("GUILD")
                            .build();
                })
                .sorted((a, b) -> Double.compare(b.getScore(), a.getScore()))
                .collect(Collectors.toList());
    }

    @Override
    public boolean isDatabaseAvailable() {
        try {
            playerNodeRepository.count();
            return true;
        } catch (DataAccessResourceFailureException ex) {
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}
