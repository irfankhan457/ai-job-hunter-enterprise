package com.aijobhunter.documentplatform.infrastructure.checksum;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class Sha256ChecksumCalculatorTest {

    @Test
    void hashesKnownValue() {
        // echo -n "abc" | sha256sum
        String hex = new Sha256ChecksumCalculator()
                .sha256Hex(new ByteArrayInputStream("abc".getBytes(StandardCharsets.UTF_8)));
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", hex);
    }
}
