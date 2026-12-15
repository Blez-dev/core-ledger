package com.example.core_ledger.external.rabbitMq.worker;


import com.example.core_ledger.external.rabbitMq.models.BrokerMessageModel;
import com.resend.Resend;
import com.resend.core.exception.ResendException;
import com.resend.services.emails.model.CreateEmailOptions;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RabbitMqWorker {

    @Value("${resend.api.key}")
    private  String resendApiKey;


    @RabbitListener(queues = "registrationOtpQueue")
    public  void sendPaymentMail(BrokerMessageModel brokerMessageModel){


        String emailMessage= """
                Hello,
                
                Your One-Time Password (OTP) for CoreLedger is:
                
                %s
                
                This code will expire in 15 minutes.
                
                For your security:
                
                Do not share this code with anyone.
                
                CoreLedger staff will never ask you to disclose your OTP.
                
                If you did not initiate this request, please disregard this message.
                
                Thank you for choosing CoreLedger.
                
                CoreLedger Security Team
                """.formatted(brokerMessageModel.getData().get("otpCode"));

        //create Resend Object
        Resend resend= new Resend(resendApiKey);
        CreateEmailOptions messageBody= CreateEmailOptions.builder()
                .from(brokerMessageModel.getFromMail()).
                to(brokerMessageModel.getToMail())
                .text(emailMessage)
                .subject("Registration Message")
                .build();
        try{
            resend.emails().send(messageBody);

        } catch (ResendException e) {
            throw new ClassCastException();
        }

    }
}
