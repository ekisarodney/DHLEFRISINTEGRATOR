package com.dhl.config;

import java.io.File;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.stereotype.Service;

@Service
public class MailClient {

	@Value("${mail.from:dhlinternationalinbox@eroapps.net}")
	private String mailFrom;

	@Autowired
	private JavaMailSender mailSender;

	public void prepareAndSend(String[] recipients, String subject, String messageToSend, Boolean htmlon) {
		MimeMessagePreparator messagePreparator = mimeMessage -> {
			MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage);
			messageHelper.setFrom(mailFrom);
			messageHelper.setTo(recipients);
			messageHelper.setSubject(subject);
			if (htmlon == true) {
				messageHelper.setText(messageToSend, true);
			} else {
				messageHelper.setText(messageToSend);
			}
		};
		try {
			mailSender.send(messagePreparator);
		} catch (MailException e) {
			System.out.println("The following Exception occured: " + e.toString());
			// runtime exception; compiler will not force you to handle it
		}
	}

	public void prepareAndSend(String[] recipients, String subject, String messageToSend, Boolean htmlon, File file,
			String fileName) {
		MimeMessagePreparator messagePreparator = mimeMessage -> {
			MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true);
			messageHelper.setFrom(mailFrom);
			messageHelper.setTo(recipients);
			messageHelper.setSubject(subject);
			messageHelper.addAttachment(fileName, file);
			if (htmlon == true) {
				messageHelper.setText(messageToSend, true);
			} else {
				messageHelper.setText(messageToSend);
			}
		};
		try {
			mailSender.send(messagePreparator);
		} catch (MailException e) {
			System.out.println("The following Exception occured: " + e.toString());
			// runtime exception; compiler will not force you to handle it
		}
	}
}
