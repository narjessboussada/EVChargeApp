package com.gestion.chargingservice.config;   // billingservice / notificationservice ailleurs

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit   // active les methodes annotees @RabbitListener
public class RabbitConfig {

    public static final String EXCHANGE = "evcharge.exchange";

    public static final String QUEUE_SESSION = "session.terminee.queue";
    public static final String KEY_SESSION = "session.terminee";

    public static final String QUEUE_FACTURE = "facture.generee.queue";
    public static final String KEY_FACTURE = "facture.generee";

    // ----- Connexion a RabbitMQ (parametres lus dans le Config Server) -----

    @Bean
    public ConnectionFactory connectionFactory(
            @Value("${spring.rabbitmq.host:localhost}") String host,
            @Value("${spring.rabbitmq.port:5672}") int port,
            @Value("${spring.rabbitmq.username:guest}") String username,
            @Value("${spring.rabbitmq.password:guest}") String password) {
        CachingConnectionFactory factory = new CachingConnectionFactory(host, port);
        factory.setUsername(username);
        factory.setPassword(password);
        return factory;
    }

    // Cree automatiquement l'echange et les files au demarrage s'ils n'existent pas
    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    // Les messages sont envoyes en JSON (et non en serialisation Java)
    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }

    // PRODUCTEUR : sert a publier les messages
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }

    // CONSOMMATEUR : sert a recevoir les messages des methodes @RabbitListener
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);
        // En cas d'erreur, le message n'est pas remis dans la file (pas de boucle infinie)
        factory.setDefaultRequeueRejected(false);
        return factory;
    }

    // ----- Echange, files et liaisons -----

    @Bean
    public DirectExchange exchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Queue queueSession() {
        return new Queue(QUEUE_SESSION, true);
    }

    @Bean
    public Queue queueFacture() {
        return new Queue(QUEUE_FACTURE, true);
    }

    @Bean
    public Binding bindingSession() {
        return BindingBuilder.bind(queueSession()).to(exchange()).with(KEY_SESSION);
    }

    @Bean
    public Binding bindingFacture() {
        return BindingBuilder.bind(queueFacture()).to(exchange()).with(KEY_FACTURE);
    }
}