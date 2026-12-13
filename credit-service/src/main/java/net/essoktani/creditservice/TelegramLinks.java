package net.essoktani.creditservice;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.UUID;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class TelegramLinks {
    private final JdbcClient db;

    TelegramLinks(JdbcClient db) {
        this.db = db;
    }

    boolean linked(String customerId) {
        return db.sql("SELECT COUNT(*) FROM telegram_link WHERE customer_id = :customer")
                .param("customer", customerId).query(Integer.class).single() > 0;
    }

    @Transactional
    public PairingCode issue(String customerId, String customerLabel) {
        if (linked(customerId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un compte Telegram est déjà associé.");
        }
        String code = UUID.randomUUID().toString().replace("-", "");
        OffsetDateTime expiry = OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(5);
        db.sql("""
                MERGE INTO telegram_link_code (customer_id, customer_label, code_hash, expires_at)
                KEY (customer_id) VALUES (:customer, :label, :hash, :expiry)
                """)
                .param("customer", customerId).param("label", customerLabel)
                .param("hash", hash(code)).param("expiry", expiry).update();
        return new PairingCode(code, expiry.toInstant());
    }

    @Transactional
    public void remove(String customerId) {
        db.sql("DELETE FROM telegram_link_code WHERE customer_id = :customer").param("customer", customerId).update();
        db.sql("DELETE FROM telegram_link WHERE customer_id = :customer").param("customer", customerId).update();
    }

    @Transactional
    public void redeem(long telegramId, String code) {
        if (!code.matches("[a-f0-9]{32}")) {
            throw invalidCode();
        }
        String codeHash = hash(code);
        var pairing = db.sql("""
                SELECT customer_id, customer_label FROM telegram_link_code
                WHERE code_hash = :hash AND expires_at > CURRENT_TIMESTAMP FOR UPDATE
                """)
                .param("hash", codeHash)
                .query((rs, row) -> new Pairing(rs.getString("customer_id"), rs.getString("customer_label")))
                .optional().orElseThrow(TelegramLinks::invalidCode);
        try {
            db.sql("""
                    INSERT INTO telegram_link (customer_id, customer_label, telegram_id, link_id)
                    VALUES (:customer, :label, :telegram, :link)
                    """)
                    .param("customer", pairing.customerId()).param("label", pairing.customerLabel())
                    .param("telegram", telegramId).param("link", UUID.randomUUID()).update();
        } catch (DuplicateKeyException exists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Une association existe déjà. Dissociez d’abord le compte dans votre espace E-Bank.");
        }
        db.sql("DELETE FROM telegram_link_code WHERE code_hash = :hash").param("hash", codeHash).update();
    }

    Link identity(long telegramId) {
        return identity(telegramId, false);
    }

    Link lockIdentity(long telegramId) {
        return identity(telegramId, true);
    }

    private Link identity(long telegramId, boolean lock) {
        String sql = "SELECT * FROM telegram_link WHERE telegram_id = :telegram";
        return db.sql(lock ? sql + " FOR UPDATE" : sql)
                .param("telegram", telegramId)
                .query((rs, row) -> new Link(rs.getString("customer_id"), rs.getString("customer_label"),
                        rs.getObject("link_id", UUID.class)))
                .optional().orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Associez d’abord votre compte Telegram depuis votre espace E-Bank."));
    }

    private static ResponseStatusException invalidCode() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Code d’association invalide, expiré ou déjà utilisé.");
    }

    private static String hash(String code) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(code.getBytes(StandardCharsets.US_ASCII)));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    record PairingCode(String code, Instant expiresAt) {}
    record Link(String customerId, String customerLabel, UUID linkId) {}
    private record Pairing(String customerId, String customerLabel) {}
}
