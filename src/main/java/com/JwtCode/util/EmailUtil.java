package com.JwtCode.util;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Component
public class EmailUtil {

    @Autowired
    private  JavaMailSender mailSender;

    public void sendSetPasswordEmail(String email) throws MessagingException
    {
       MimeMessage mimeMessage=mailSender.createMimeMessage();
       MimeMessageHelper mimeMessageHelper=new MimeMessageHelper(mimeMessage);

       mimeMessageHelper.setTo(email);
       mimeMessageHelper.setSubject("Set Password");
       mimeMessageHelper.setText("""
               <div>
               <a href="http://localhost:8080/auth/set-password?email=%s" target="_blank">Click link to set password</a>
               
               </div>
               """.formatted(email),true);
       mailSender.send(mimeMessage);



    }
}
