package com.real.interview.controller;

import com.real.interview.service.CronExpressionParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.real.interview.producer.KafkaMessageProducer;

import java.time.LocalDateTime;

@RestController
public class FamController {
    // public static final Logger logger =
    // LoggerFactory.getLogger(FamController.class);

    Logger logger = LoggerFactory.getLogger(FamController.class);

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    KafkaMessageProducer kafkaMessageProducer;

    @Autowired
    private CronExpressionParser cronParser;



    @RequestMapping(path = "/health", method = RequestMethod.GET)
    public ResponseEntity<String> healthCheck() {
        LocalDateTime next = cronParser.calculateNextRunTime("0 */5 * * * *");
        System.out.println("Next run: " + next);
        return ResponseEntity.ok("SUCCESS "+ next );
    }

    @RequestMapping(path = "/db/health", method = RequestMethod.GET)
    public String healthCheckV4() {
        kafkaMessageProducer.sendMessage("test", "hello world1");
        return "Success";
    }

}
