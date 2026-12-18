package com.example.core_ledger.external.rabbitMq.producer;


import com.example.core_ledger.external.rabbitMq.models.BrokerMessageModel;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class RabbitMqProducer {
    private final RabbitTemplate rabbitTemplate;

    public RabbitMqProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendOtpMail(BrokerMessageModel brokerMessageModel){
        rabbitTemplate.convertAndSend("registrationOtpExchange","registrationLoginOtp",brokerMessageModel);
    }

    public void sendRegistrationMail(BrokerMessageModel brokerMessageModel){
        rabbitTemplate.convertAndSend("registration.exchange","registration.key",brokerMessageModel);
    }
}
