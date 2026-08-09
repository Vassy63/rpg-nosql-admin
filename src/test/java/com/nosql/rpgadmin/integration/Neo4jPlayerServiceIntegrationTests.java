package com.nosql.rpgadmin.integration;

import com.nosql.rpgadmin.domain.neo4j.CharacterNode;
import com.nosql.rpgadmin.domain.neo4j.ClassNode;
import com.nosql.rpgadmin.domain.neo4j.PlayerNode;
import com.nosql.rpgadmin.dto.neo4j.PlayerByClassDto;
import com.nosql.rpgadmin.repository.neo4j.Neo4jPlayerRepository;
import com.nosql.rpgadmin.service.PlayerByClassServiceNeo4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.Neo4jContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
    "app.database.neo4j.enabled=true",
    "spring.data.mongodb.auto-index-creation=false"
})
@ActiveProfiles("docker")
@Testcontainers
public class Neo4jPlayerServiceIntegrationTests {

    @Container
    static Neo4jContainer<?> neo4jContainer = new Neo4jContainer<>("neo4j:5-community")
            .withAdminPassword("testpassword");

    @DynamicPropertySource
    static void neo4jProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.neo4j.uri", neo4jContainer::getBoltUrl);
        registry.add("spring.neo4j.authentication.username", () -> "neo4j");
        registry.add("spring.neo4j.authentication.password", neo4jContainer::getAdminPassword);
        
        // Disable others
        registry.add("spring.data.mongodb.uri", () -> "mongodb://localhost:27017/dummy");
        registry.add("spring.cassandra.contact-points", () -> "localhost");
        registry.add("app.database.mongodb.enabled", () -> "false");
        registry.add("app.database.redis.enabled", () -> "false");
        registry.add("app.database.cassandra.enabled", () -> "false");
    }

    @Autowired
    private Neo4jPlayerRepository neo4jPlayerRepository;

    @Autowired
    private PlayerByClassServiceNeo4j playerByClassService;

    @BeforeEach
    void setUp() {
        neo4jPlayerRepository.deleteAll();

        // Create test data
        ClassNode warriorClass = ClassNode.builder().classId("CLS001").className("Warrior").build();
        ClassNode mageClass = ClassNode.builder().classId("CLS002").className("Mage").build();

        CharacterNode char1 = CharacterNode.builder().characterId("NV001").name("Arthur").characterClass(warriorClass).build();
        CharacterNode char2 = CharacterNode.builder().characterId("NV002").name("Merlin").characterClass(mageClass).build();
        CharacterNode char3 = CharacterNode.builder().characterId("NV003").name("Lancelot").characterClass(warriorClass).build();

        PlayerNode player1 = PlayerNode.builder().playerId("TK001").characters(List.of(char1)).build();
        PlayerNode player2 = PlayerNode.builder().playerId("TK002").characters(List.of(char2, char3)).build();

        neo4jPlayerRepository.saveAll(List.of(player1, player2));
    }

    @Test
    @DisplayName("Tìm kiếm đúng Warrior (CLS001)")
    void testFindPlayersByClassId_Warrior() {
        List<PlayerByClassDto> results = playerByClassService.findPlayersByClass("CLS001");

        assertThat(results).hasSize(2);
        
        // Ensure no duplicates and correctness
        assertThat(results).extracting("playerId").containsExactlyInAnyOrder("TK001", "TK002");
        assertThat(results).extracting("characterName").containsExactlyInAnyOrder("Arthur", "Lancelot");
        
        // All should be CLS001
        assertThat(results).allMatch(dto -> "CLS001".equals(dto.getClassId()));
    }

    @Test
    @DisplayName("Class không có ai hoặc không tồn tại trả về rỗng")
    void testFindPlayersByClassId_Empty() {
        List<PlayerByClassDto> results = playerByClassService.findPlayersByClass("CLS999");
        assertThat(results).isEmpty();
    }
}
