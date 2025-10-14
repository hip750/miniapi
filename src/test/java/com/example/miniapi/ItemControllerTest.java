package com.example.miniapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ItemControllerV2.class)
class ItemControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ItemService service;

    @Test
    void create_and_get() throws Exception {
        when(service.create(anyString()))
                .thenReturn(new ItemEntity(1L, "t1"));
        when(service.get(1L))
                .thenReturn(new ItemEntity(1L, "t1"));

        mvc.perform(post("/api/v2/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"t1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("t1"));

        mvc.perform(get("/api/v2/items/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("t1"));
    }

    @Test
    void validate_bad_request() throws Exception {
        mvc.perform(post("/api/v2/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest());
    }
}