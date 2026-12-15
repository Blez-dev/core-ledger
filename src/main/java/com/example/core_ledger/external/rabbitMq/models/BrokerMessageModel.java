package com.example.core_ledger.external.rabbitMq.models;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;


@Data
@NoArgsConstructor
public class BrokerMessageModel {
    private String fromMail;
    private String toMail;
    private Map<String,String> data;
}
