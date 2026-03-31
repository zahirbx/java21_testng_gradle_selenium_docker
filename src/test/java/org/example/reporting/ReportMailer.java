package org.example.reporting;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Objects;
import java.util.Properties;
import java.util.stream.Stream;

public final class ReportMailer {
    private ReportMailer() {
    }

    public static void main(String[] args) throws Exception {
        Path reportPath = Path.of(System.getProperty("report.path", "build/reports/tests/test/index.html"));
        Path resultsPath = Path.of(System.getProperty("results.path", "build/test-results/test"));
        TestTotals totals = parseTestTotals(resultsPath);
        boolean onFailureOnly = Boolean.parseBoolean(System.getProperty("email.onFailureOnly", "false"));

        if (onFailureOnly && totals.failures() == 0 && totals.errors() == 0) {
            System.out.println("All tests passed. Skipping email due to email.onFailureOnly=true");
            return;
        }

        String smtpHost = requiredEnv("SMTP_HOST");
        String smtpPort = envOrDefault("SMTP_PORT", "587");
        String smtpUser = requiredEnv("SMTP_USERNAME");
        String smtpPassword = requiredEnv("SMTP_PASSWORD");
        String from = envOrDefault("REPORT_EMAIL_FROM", smtpUser);
        String to = requiredEnv("REPORT_EMAIL_TO");
        String subject = envOrDefault("REPORT_EMAIL_SUBJECT", "Selenium Test Report - " + Instant.now());

        String body = buildSummary(reportPath, totals);

        Session session = createSession(smtpHost, smtpPort, smtpUser, smtpPassword);
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(from));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        message.setSubject(subject);

        MimeMultipart multipart = new MimeMultipart();
        MimeBodyPart textPart = new MimeBodyPart();
        textPart.setText(body);
        multipart.addBodyPart(textPart);

        if (Files.exists(reportPath)) {
            MimeBodyPart attachmentPart = new MimeBodyPart();
            attachmentPart.setDataHandler(new jakarta.activation.DataHandler(
                    new ByteArrayDataSource(Files.readAllBytes(reportPath), "text/html")));
            attachmentPart.setFileName(reportPath.getFileName().toString());
            multipart.addBodyPart(attachmentPart);
        }

        message.setContent(multipart);
        Transport.send(message);
        System.out.println("Email report sent to " + to);
    }

    private static Session createSession(String smtpHost, String smtpPort, String smtpUser, String smtpPassword) {
        Properties properties = new Properties();
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.host", smtpHost);
        properties.put("mail.smtp.port", smtpPort);

        return Session.getInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(smtpUser, smtpPassword);
            }
        });
    }

    private static String buildSummary(Path reportPath, TestTotals totals) {
        String attachmentStatus = Files.exists(reportPath)
                ? "Attached HTML report: " + reportPath
                : "HTML report not found at: " + reportPath;

        return "Automated test execution finished.\n\n"
                + "Tests: " + totals.tests() + "\n"
                + "Failures: " + totals.failures() + "\n"
                + "Errors: " + totals.errors() + "\n"
                + "Skipped: " + totals.skipped() + "\n"
                + "Duration (s): " + totals.timeSeconds() + "\n\n"
                + attachmentStatus;
    }

    private static TestTotals parseTestTotals(Path reportsDir) throws Exception {
        if (!Files.exists(reportsDir)) {
            return new TestTotals(0, 0, 0, 0, 0.0);
        }

        int tests = 0;
        int failures = 0;
        int errors = 0;
        int skipped = 0;
        double time = 0.0;

        try (Stream<Path> xmlFiles = Files.list(reportsDir).filter(path -> path.toString().endsWith(".xml"))) {
            for (Path xmlFile : (Iterable<Path>) xmlFiles::iterator) {
                var documentBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
                var document = documentBuilder.parse(xmlFile.toFile());
                var suites = document.getElementsByTagName("testsuite");
                if (suites.getLength() == 0) {
                    continue;
                }

                var suite = suites.item(0);
                var attributes = suite.getAttributes();
                tests += parseInt(attributes.getNamedItem("tests").getTextContent());
                failures += parseInt(attributes.getNamedItem("failures").getTextContent());
                errors += parseInt(attributes.getNamedItem("errors").getTextContent());
                skipped += parseInt(attributes.getNamedItem("skipped").getTextContent());
                time += parseDouble(attributes.getNamedItem("time").getTextContent());
            }
        }

        return new TestTotals(tests, failures, errors, skipped, time);
    }

    private static int parseInt(String value) {
        return Integer.parseInt(Objects.requireNonNullElse(value, "0"));
    }

    private static double parseDouble(String value) {
        return Double.parseDouble(Objects.requireNonNullElse(value, "0"));
    }

    private static String requiredEnv(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing required environment variable: " + key);
        }
        return value;
    }

    private static String envOrDefault(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value;
    }

    private record TestTotals(int tests, int failures, int errors, int skipped, double timeSeconds) {
    }
}


