package com.example.mod;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Automated mod metadata test — runs under `./gradlew test`. */
public class ModMetadataTest {
    @Test
    void modIdIsResolved() {
        var stream = ExampleMod.class.getClassLoader()
                .getResourceAsStream("fabric.mod.json");
        var json = new Gson().fromJson(
                new InputStreamReader(stream, StandardCharsets.UTF_8), java.util.Map.class);
        assertEquals("example-mod", json.get("id"));
    }
}
