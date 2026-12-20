package com.weekendapp.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PodInfoTest {

    @Test
    void returnsConfiguredPodId() {
        assertEquals("weekendapp-abc123", new PodInfo("weekendapp-abc123").getPodId());
    }
}
