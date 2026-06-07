package com.cropdeal.dealer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DealerServiceApplicationTest {

    @Test
    void applicationInstance_canBeCreated() {
        DealerServiceApplication application = new DealerServiceApplication();
        assertNotNull(application);
    }
}
