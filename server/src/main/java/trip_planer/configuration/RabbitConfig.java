package trip_planer.configuration;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String TRIP_EXCHANGE = "trip.exchange";
    
    // Для создания чата
    public static final String CHAT_CREATE_QUEUE = "chat.create.queue";
    public static final String CHAT_CREATE_ROUTING_KEY = "chat.create.routing.key";
    
    // Для добавления участника в чат
    public static final String CHAT_ADD_PARTICIPANT_QUEUE = "chat.add.participant.queue";
    public static final String CHAT_ADD_PARTICIPANT_ROUTING_KEY = "chat.add.participant.routing.key";

    @Bean
    public Queue chatCreateQueue() { 
        return new Queue(CHAT_CREATE_QUEUE, true); 
    }
    
    @Bean
    public Queue chatAddParticipantQueue() { 
        return new Queue(CHAT_ADD_PARTICIPANT_QUEUE, true); 
    }

    @Bean
    public TopicExchange tripExchange() { 
        return new TopicExchange(TRIP_EXCHANGE); 
    }

    @Bean
    public Binding chatCreateBinding(Queue chatCreateQueue, TopicExchange tripExchange) {
        return BindingBuilder.bind(chatCreateQueue).to(tripExchange).with(CHAT_CREATE_ROUTING_KEY);
    }
    
    @Bean
    public Binding chatAddParticipantBinding(Queue chatAddParticipantQueue, TopicExchange tripExchange) {
        return BindingBuilder.bind(chatAddParticipantQueue).to(tripExchange).with(CHAT_ADD_PARTICIPANT_ROUTING_KEY);
    }

    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}