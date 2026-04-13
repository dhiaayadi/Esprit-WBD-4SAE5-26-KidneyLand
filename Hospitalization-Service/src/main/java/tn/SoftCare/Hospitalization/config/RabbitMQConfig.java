package tn.SoftCare.Hospitalization.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String QUEUE = "patient_discharge_queue";
    public static final String EXCHANGE = "hospitalization_exchange";
    public static final String ROUTING_KEY = "patient_discharge_routingKey";

    @Bean
    public Queue queue() { return new Queue(QUEUE); }

    @Bean
    public TopicExchange exchange() { return new TopicExchange(EXCHANGE); }

    @Bean
    public Binding binding(Queue queue, TopicExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(ROUTING_KEY);
    }

    // 🌟 Permet d'envoyer des objets Java qui seront transformés en JSON
    @Bean
    public MessageConverter converter() { return new Jackson2JsonMessageConverter(); }
}