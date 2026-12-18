package com.example.core_ledger.external.rabbitMq;


import com.rabbitmq.client.AMQP;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfiguration {


    //create a bean for converter
    @Bean
    public MessageConverter messageConverter(){
        return new JacksonJsonMessageConverter();
    }

    //tweak rabbitMQ template
    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory connectionFactory){
        RabbitTemplate rabbitTemplate= new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        return rabbitTemplate;

    }


    //For otp email
    @Bean
    public DirectExchange otpExchange(){
        return  new DirectExchange("registrationOtpExchange");
    }


    @Bean
    public Queue loginOtpQueue(){
        return  new Queue("registrationOtpQueue");
    }

    @Bean
    public Binding loginOtpBinding(){
        return BindingBuilder.bind(loginOtpQueue()).to(otpExchange()).with("registrationLoginOtp");
    }


    //For registration email
    @Bean
    public DirectExchange registrationExchange(){
        return  new DirectExchange("registration.exchange");
    }

    @Bean
    public Queue registrationQueue(){
        return new Queue("registration.queue");
    }
    @Bean
    public Binding registrationBinding(){
        return BindingBuilder.bind(registrationQueue()).to(registrationExchange()).with("registration.key");
    }

}
