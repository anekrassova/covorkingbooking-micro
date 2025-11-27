package org.example.notificationservice.controller;

import org.example.notificationservice.DTO.EmailRequest;
import org.example.notificationservice.service.MailSender;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mail")
public class MailController {

    @Autowired
    private MailSender mailSender;

    @PostMapping("/send")
    public void sendEmail(@RequestBody EmailRequest emailRequest) {
        mailSender.sendMail(
                emailRequest.getTo(),
                emailRequest.getSubject(),
                emailRequest.getContent()
        );
    }
}

