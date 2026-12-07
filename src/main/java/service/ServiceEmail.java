package service;

import java.util.Properties;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

public class ServiceEmail{
	private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static final String EXPEDITEUR = "sedera2001@gmail.com";
    private static final String MOT_DE_PASSE = "lhgs qmde iqab tdvw";
    
    public static void envoyerEmailConfirmation(String emailDestinataire,String token,boolean isInscription) throws MessagingException, ServiceEmailException{
    	Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);
        
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EXPEDITEUR, MOT_DE_PASSE);
            }
        });
        
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(EXPEDITEUR));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(emailDestinataire));
        String corps="";
        if(isInscription) {
            message.setSubject("Confirmez votre inscription");
            
            corps = "Bonjour,\n\n"
                    + "Merci pour votre inscription. \n\n"
                    + "Votre code de confirmation est: "+token + "\n\n"
                    + "Cordialement.";
        }
        else {
            message.setSubject("Confirmez votre modification");
            
            corps = "Bonjour,\n\n"
                    + "Vous voulez vraiment apporter des modifications à votre compte Sedera ?. \n\n"
                    + "Si oui,voici votre code de confirmation : "+token + "\n\n"
                    + "Cordialement.";
        }
        if(emailDestinataire.contains("@")){
        	throw new ServiceEmailException("invalid email");
        }
        else {
	        message.setText(corps);
	        Transport.send(message);
        }
    }
}