package com.example._5taskmanageremail.service;

import com.example._5taskmanageremail.model.Task;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

@Service
public class EmailService {

    // FIX 2: plain placeholders, so the CSS is a normal "width:100%".
    // (The old "100%%" is only valid inside String.format, and these were never formatted.)
    private static final String OVERDUE_TEMPLATE = """
        <html>
        <body style="font-family:Arial,sans-serif;padding:20px;">
          <h2 style="color:#cc0000;">Overdue Task Alert</h2>
          <p>This task is overdue:</p>
          <table style="border:1px solid #ddd;padding:10px;width:100%;">
            <tr><td><strong>Task:</strong></td><td>{{title}}</td></tr>
            <tr><td><strong>Due date:</strong></td><td>{{dueDate}}</td></tr>
            <tr><td><strong>Priority:</strong></td><td>{{priority}}</td></tr>
          </table>
          <p>Please complete it as soon as possible.</p>
          <p style="color:#999;font-size:12px;">Task Manager App</p>
        </body>
        </html>
        """;

    private static final String ASSIGNED_TEMPLATE = """
        <html>
        <body style="font-family:Arial,sans-serif;padding:20px;">
          <h2 style="color:#0f6e56;">New task assigned to you</h2>
          <table style="border:1px solid #ddd;padding:10px;width:100%;">
            <tr><td><strong>Task:</strong></td><td>{{title}}</td></tr>
            <tr><td><strong>Due date:</strong></td><td>{{dueDate}}</td></tr>
            <tr><td><strong>Priority:</strong></td><td>{{priority}}</td></tr>
            <tr><td><strong>Description:</strong></td><td>{{description}}</td></tr>
          </table>
          <p style="color:#999;font-size:12px;">Task Manager App</p>
        </body>
        </html>
        """;

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Returns true only if the mail was handed to the SMTP server.
    public boolean sendOverdueReminder(Task task) {
        return send(task, "Overdue task reminder: " + task.getTitle(), OVERDUE_TEMPLATE);
    }

    public void sendTaskAssignedEmail(Task task) {
        send(task, "New task assigned: " + task.getTitle(), ASSIGNED_TEMPLATE);
    }

    private boolean send(Task task, String subject, String template) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(task.getAssigneeEmail());
            helper.setSubject(subject);
            helper.setText(render(template, task), true); // true = HTML
            mailSender.send(message);
            return true;
        } catch (MessagingException | MailException e) {
            // MailException (for example SMTP down) is unchecked. If it escaped, it would
            // roll back createTask(), so a mail problem would also lose the new task.
            System.err.println("Failed to send email to " + task.getAssigneeEmail() + ": " + e.getMessage());
            return false;
        }
    }

    // htmlEscape stops a title like "<script>" from being injected into the email.
    private String render(String template, Task task) {
        return template
                .replace("{{title}}", esc(task.getTitle()))
                .replace("{{dueDate}}", esc(String.valueOf(task.getDueDate())))
                .replace("{{priority}}", esc(String.valueOf(task.getPriority())))
                .replace("{{description}}", esc(task.getDescription()));
    }

    private String esc(String value) {
        return value == null ? "" : HtmlUtils.htmlEscape(value);
    }
}

//@Service
//public class EmailService {
//
//    private final JavaMailSender mailSender; // Spring provides this bean automatically
//
//    @Value("${app.mail.from}")
//    private String fromEmail;
//
//    public EmailService(JavaMailSender mailSender) {
//        this.mailSender = mailSender;
//    }
//
//    // ── Send overdue reminder email ────────────────────
//    public void sendOverdueReminder(Task task) {
//        try {
//            MimeMessage message = mailSender.createMimeMessage();
//            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
//
//            helper.setFrom(fromEmail);
//            helper.setTo(task.getAssigneeEmail());
//            helper.setSubject("⚠️ Overdue Task Reminder: " + task.getTitle());
//            helper.setText(buildOverdueEmailHtml(task), true); // true = HTML email
//
//            mailSender.send(message);
//            System.out.println("📧 Reminder sent to: " + task.getAssigneeEmail());
//
//        } catch (MessagingException e) {
//            System.err.println("Failed to send email: " + e.getMessage());
//        }
//    }
//
//    // ── Send task assigned notification ───────────────
//    public void sendTaskAssignedEmail(Task task) {
//        try {
//            MimeMessage message = mailSender.createMimeMessage();
//            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
//
//            helper.setFrom(fromEmail);
//            helper.setTo(task.getAssigneeEmail());
//            helper.setSubject("✅ New Task Assigned: " + task.getTitle());
//            helper.setText(buildAssignedEmailHtml(task), true);
//
//            mailSender.send(message);
//
//        } catch (MessagingException e) {
//            System.err.println("Failed to send email: " + e.getMessage());
//        }
//    }
//
//    // ── HTML email templates ───────────────────────────
//    private String buildOverdueEmailHtml(Task task) {
//        return """
//            <html>
//            <body style="font-family:Arial,sans-serif;
//                            padding:20px;">
//              <h2 style="color:#cc0000;">⚠️ Overdue Task Alert</h2>
//              <p>Hi, this is a reminder that the following task is overdue:</p>
//              <table style="border:1px solid #ddd;padding:10px;width:100%;">
//                <tr><td><strong>Task:</strong></td><td>""" + task.getTitle() + """
//                </td></tr>
//                <tr><td><strong>Due Date:</strong></td><td>""" + task.getDueDate() + """
//                </td></tr>
//                <tr><td><strong>Priority:</strong></td><td>""" + task.getPriority() + """
//                </td></tr>
//              </table>
//              <p>Please complete this task as soon as possible.</p>
//              <p style="color:#999;font-size:12px;">Task Manager App</p>
//            </body>
//            </html>
//            """;
//    }
//
//    private String buildAssignedEmailHtml(Task task) {
//        return """
//            <html>
//            <body style="font-family:Arial,sans-serif;padding:20px;">
//              <h2 style="color:#0f6e56;">✅ New Task Assigned to You</h2>
//              <table style="border:1px solid #ddd;padding:10px;width:100%;">
//                <tr><td><strong>Task:</strong></td><td>""" + task.getTitle() + """
//                </td></tr>
//                <tr><td><strong>Due Date:</strong></td><td>""" + task.getDueDate() + """
//                </td></tr>
//                <tr><td><strong>Priority:</strong></td><td>""" + task.getPriority() + """
//                </td></tr>
//                <tr><td><strong>Description:</strong></td><td>""" + task.getDescription() + """
//                </td></tr>
//              </table>
//              <p style="color:#999;font-size:12px;">Task Manager App</p>
//            </body>
//            </html>
//            """;
//    }
//}
