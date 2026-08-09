package com.nosql.rpgadmin.controller;

import com.nosql.rpgadmin.dto.neo4j.PlayerByClassDto;
import com.nosql.rpgadmin.service.port.PlayerByClassService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/neo4j/players-by-class")
@RequiredArgsConstructor
public class Neo4jPlayerController {

    private final PlayerByClassService playerByClassService;

    @Value("${app.database.neo4j.enabled:false}")
    private boolean neo4jEnabled;

    @GetMapping
    public String getPlayersByClass(
            @RequestParam(required = false) String classId,
            Model model) {

        model.addAttribute("neo4jEnabled", neo4jEnabled);
        model.addAttribute("activePage", "neo4j-players");
        
        // Cung cấp danh sách các class để chọn trong dropdown
        Map<String, String> classes = Map.of(
            "CLS001", "Warrior",
            "CLS002", "Mage",
            "CLS003", "Assassin",
            "CLS004", "Archer",
            "CLS005", "Paladin"
        );
        model.addAttribute("classes", classes);
        model.addAttribute("selectedClassId", classId);

        if (classId != null && !classId.isEmpty()) {
            List<PlayerByClassDto> results = playerByClassService.findPlayersByClass(classId);
            model.addAttribute("results", results);
        }

        return "neo4j/players-by-class";
    }
}
