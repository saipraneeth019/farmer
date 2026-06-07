package com.cropdeal.admin;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdminServiceApplicationTest {

    @Test
    void applicationInstance_canBeCreated() {
        AdminServiceApplication application = new AdminServiceApplication();
        assertNotNull(application);
    }
}
