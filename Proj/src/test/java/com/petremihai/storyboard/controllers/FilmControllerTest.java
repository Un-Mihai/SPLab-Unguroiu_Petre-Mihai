package com.petremihai.storyboard.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Test end-to-end pe H2: add -> view -> summary
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FilmControllerTest {

    @Autowired
    private MockMvc mvc;

    private long create(String url, String json) throws Exception {
        MvcResult result = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn();
        Matcher m = Pattern.compile("\"id\":(\\d+)").matcher(result.getResponse().getContentAsString());
        if (!m.find()) throw new AssertionError("no id in response");
        return Long.parseLong(m.group(1));
    }

    @Test
    void addViewAndSummarizeFilm() throws Exception {
        long film = create("/api/films", "{\"title\":\"Film test\",\"director\":\"X\",\"genre\":\"SF\"}");
        long scene = create("/api/films/" + film + "/scenes", "{\"title\":\"Scena 1\",\"location\":\"Luna\"}");
        long shot = create("/api/scenes/" + scene + "/shots", "{\"title\":\"Cadru 1\",\"shotType\":\"WIDE\"}");
        create("/api/shots/" + shot + "/elements", "{\"type\":\"duration\",\"seconds\":90}");
        create("/api/shots/" + shot + "/elements", "{\"type\":\"budget\",\"description\":\"Costume\",\"amount\":200}");
        create("/api/shots/" + shot + "/elements", "{\"type\":\"script\",\"characterName\":\"Robo\",\"text\":\"Beep\"}");

        mvc.perform(get("/api/films/" + film))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.scenes[0].shots[0].elements.length()").value(3))
                .andExpect(jsonPath("$.scenes[0].shots[0].elements[0].type").value("duration"));

        mvc.perform(get("/api/films/" + film + "/summary").param("cost", "contingency"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDuration").value("1:30"))
                .andExpect(jsonPath("$.totalBudget").value(220.0))
                .andExpect(jsonPath("$.scriptLineCount").value(1));

        mvc.perform(get("/api/films/" + film + "/render"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Robo: \"Beep\"")));
    }

    @Test
    void validationAndNotFound() throws Exception {
        mvc.perform(post("/api/films").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/films/987654"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/films/987654/summary").param("cost", "nope"))
                .andExpect(status().isBadRequest());
    }
}
