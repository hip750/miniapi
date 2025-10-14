package com.example.miniapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ItemIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("testdb").withUsername("test").withPassword("test");

    @DynamicPropertySource
    static void dataSourceProps(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", postgres::getJdbcUrl);
        r.add("spring.datasource.username", postgres::getUsername);
        r.add("spring.datasource.password", postgres::getPassword);
        r.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop"); // ★追加
        r.add("spring.jpa.database-platform",
                () -> "org.hibernate.dialect.PostgreSQLDialect");
    }

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate rest;

    @Test
    void createAndGet() {
        // v2 なら必ず URL も v2 に
        var base = "http://localhost:" + port + "/api/v2/items";

        var headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        var json = """
      {"name":"p1"}
    """;
        var http = new HttpEntity<>(json, headers);

        // ★ 生のレスポンスを文字列で確認
        ResponseEntity<String> createdRaw = rest.postForEntity(base, http, String.class);
        System.out.println("POST status = " + createdRaw.getStatusCode());
        System.out.println("POST body   = " + createdRaw.getBody());
        assertThat(createdRaw.getStatusCode().is2xxSuccessful()).isTrue();

        // 型付きで改めて
        ResponseEntity<ItemControllerV2.ItemDto> createdRes =
                rest.postForEntity(base, http, ItemControllerV2.ItemDto.class);
        var created = Objects.requireNonNull(createdRes.getBody(), "created body is null");
        assertThat(created.name()).isEqualTo("p1");

        ResponseEntity<String> gotRaw =
                rest.getForEntity(base + "/" + created.id(), String.class);
        System.out.println("GET  status = " + gotRaw.getStatusCode());
        System.out.println("GET  body   = " + gotRaw.getBody());
        assertThat(gotRaw.getStatusCode().is2xxSuccessful()).isTrue();

        ResponseEntity<ItemControllerV2.ItemDto> gotRes =
                rest.getForEntity(base + "/" + created.id(), ItemControllerV2.ItemDto.class);
        var got = Objects.requireNonNull(gotRes.getBody(), "get body is null");
        assertThat(got.name()).isEqualTo("p1");
    }
}
