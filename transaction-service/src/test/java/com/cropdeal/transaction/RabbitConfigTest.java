package com.cropdeal.transaction;

import com.cropdeal.transaction.config.RabbitConfig;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class RabbitConfigTest {

    @Test
    void paymentEventsQueue_isDurableAndNamedCorrectly() {
        RabbitConfig config = new RabbitConfig();
        Queue queue = config.paymentEventsQueue();

        assertEquals("cropdeal.payment.events", queue.getName());
        assertTrue(queue.isDurable());
    }

    @Test
    void messageConverter_returnsJackson2JsonMessageConverter() {
        RabbitConfig config = new RabbitConfig();
        Jackson2JsonMessageConverter converter = config.messageConverter();

        assertNotNull(converter);
    }

    @Test
    void rabbitTemplate_createsTemplateWithConverter() {
        RabbitConfig config = new RabbitConfig();
        ConnectionFactory connectionFactory = mock(ConnectionFactory.class);
        Jackson2JsonMessageConverter converter = config.messageConverter();

        RabbitTemplate template = config.rabbitTemplate(connectionFactory, converter);

        assertNotNull(template);
        assertEquals(converter, template.getMessageConverter());
    }
}
