package tn.SoftCare.Clinical.Monitoring.config;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "hospital.exchange";
    public static final String ALERTS_QUEUE = "clinical.alerts.queue";
    public static final String ROUTING_KEY = "vitals.alert.#";

    // 🌟 AJOUTEZ CETTE LIGNE : Le nom doit correspondre exactement à l'erreur
    public static final String DISCHARGE_QUEUE = "patient_discharge_queue";


    @Bean
    public Queue alertsQueue() {
        return new Queue(ALERTS_QUEUE, true);
    }

    // 🌟 AJOUTEZ CE BEAN : Pour que Spring crée la file au démarrage
    @Bean
    public Queue dischargeQueue() {
        return new Queue(DISCHARGE_QUEUE, true);
    }

    @Bean
    public TopicExchange hospitalExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Binding binding(Queue alertsQueue, TopicExchange hospitalExchange) {
        return BindingBuilder.bind(alertsQueue).to(hospitalExchange).with(ROUTING_KEY);
    }

    // Optionnel mais recommandé : lier aussi la file de sortie à l'exchange si besoin
    @Bean
    public Binding dischargeBinding(Queue dischargeQueue, TopicExchange hospitalExchange) {
        return BindingBuilder.bind(dischargeQueue).to(hospitalExchange).with("patient.discharge");
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
    // 🌟 LA PIÈCE MANQUANTE : On force RabbitTemplate à utiliser votre JSON !
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
}