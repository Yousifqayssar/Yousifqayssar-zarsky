package com.skyzar.zar.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Properties
import javax.mail.Authenticator
import javax.mail.Message
import javax.mail.PasswordAuthentication
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

// ── SMTP credentials ────────────────────────────────────────────────────────
// Replace these with your Gmail address and App Password.
// To get an App Password: Google Account → Security → 2-Step Verification → App passwords
private const val SMTP_SENDER_EMAIL    = "your_gmail@gmail.com"
private const val SMTP_SENDER_PASSWORD = "xxxx xxxx xxxx xxxx"   // 16-char App Password
// ─────────────────────────────────────────────────────────────────────────────

suspend fun sendTicketEmail(to: String, subject: String, body: String) {
    withContext(Dispatchers.IO) {
        try {
            val props = Properties().apply {
                put("mail.smtp.host",                 "smtp.gmail.com")
                put("mail.smtp.port",                 "465")
                put("mail.smtp.auth",                 "true")
                put("mail.smtp.socketFactory.port",   "465")
                put("mail.smtp.socketFactory.class",  "javax.net.ssl.SSLSocketFactory")
                put("mail.smtp.socketFactory.fallback","false")
            }
            val session = Session.getInstance(props, object : Authenticator() {
                override fun getPasswordAuthentication() =
                    PasswordAuthentication(SMTP_SENDER_EMAIL, SMTP_SENDER_PASSWORD)
            })
            val message = MimeMessage(session).apply {
                setFrom(InternetAddress(SMTP_SENDER_EMAIL, "SkyZar"))
                addRecipient(Message.RecipientType.TO, InternetAddress(to))
                setSubject(subject)
                setText(body)
            }
            Transport.send(message)
        } catch (_: Exception) { }
    }
}
