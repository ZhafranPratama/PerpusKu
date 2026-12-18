package com.perpusku.service;

import com.perpusku.model.Denda;
import javax.servlet.ServletContext;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Integrasi Payment Gateway Midtrans Snap (Sandbox) untuk pembayaran denda perpustakaan.
 * Mendukung mode Live Sandbox (dengan ServerKey & ClientKey di WEB-INF/midtrans.properties)
 * maupun mode Simulasi Lokal jika key belum dikonfigurasi.
 */
public class MidtransService {

    private String serverKey = "";
    private String clientKey = "";
    private boolean production = false;

    public MidtransService(ServletContext context) {
        if (context != null) {
            try (InputStream is = context.getResourceAsStream("/WEB-INF/midtrans.properties")) {
                if (is != null) {
                    Properties p = new Properties();
                    p.load(is);
                    this.serverKey = p.getProperty("midtrans.server.key", "").trim();
                    this.clientKey = p.getProperty("midtrans.client.key", "").trim();
                    this.production = Boolean.parseBoolean(p.getProperty("midtrans.is.production", "false"));
                }
            } catch (IOException ignored) {
            }
        }
    }

    public boolean isLiveConfigured() {
        return serverKey != null && !serverKey.isEmpty()
                && !serverKey.contains("YOUR_SERVER_KEY_HERE")
                && clientKey != null && !clientKey.isEmpty()
                && !clientKey.contains("YOUR_CLIENT_KEY_HERE");
    }

    public String getClientKey() {
        return clientKey;
    }

    public String getSnapJsUrl() {
        return production
                ? "https://app.midtrans.com/snap/snap.js"
                : "https://app.sandbox.midtrans.com/snap/snap.js";
    }

    public SnapResult createSnapTransaction(Denda denda) {
        String orderId = "PERPUSKU-" + denda.getIdDenda() + "-" + System.currentTimeMillis();
        long amount = Math.round(denda.getTotal());
        if (amount <= 0) {
            return new SnapResult(orderId, null, true, "Denda bernilai Rp 0.");
        }

        if (!isLiveConfigured()) {
            return new SnapResult(orderId, "SIMULATED-SNAP-" + orderId, true,
                    "Mode Simulasi Midtrans aktif (isi WEB-INF/midtrans.properties untuk Snap Sandbox asli).");
        }

        String endpoint = production
                ? "https://app.midtrans.com/snap/v1/transactions"
                : "https://app.sandbox.midtrans.com/snap/v1/transactions";

        String nama = denda.getTransaksi().getAnggota().getNama().replace("\"", "'");
        String email = denda.getTransaksi().getAnggota().getEmail().replace("\"", "'");
        String judul = denda.getTransaksi().getItem().getJudul().replace("\"", "'");

        String jsonBody = String.format(
                "{\"transaction_details\":{\"order_id\":\"%s\",\"gross_amount\":%d}," +
                "\"item_details\":[{\"id\":\"%s\",\"price\":%d,\"quantity\":1,\"name\":\"Denda: %s\"}]," +
                "\"customer_details\":{\"first_name\":\"%s\",\"email\":\"%s\"}}",
                orderId, amount, denda.getIdDenda(), amount,
                judul.length() > 40 ? judul.substring(0, 40) : judul,
                nama, email
        );

        String auth = Base64.getEncoder().encodeToString((serverKey + ":").getBytes(StandardCharsets.UTF_8));
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("Authorization", "Basic " + auth)
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                Matcher m = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"").matcher(response.body());
                if (m.find()) {
                    return new SnapResult(orderId, m.group(1), false, "Snap token berhasil dibuat.");
                }
            }
            return new SnapResult(orderId, "SIMULATED-SNAP-" + orderId, true,
                    "Fallback simulasi (Midtrans HTTP " + response.statusCode() + ").");
        } catch (Exception e) {
            return new SnapResult(orderId, "SIMULATED-SNAP-" + orderId, true,
                    "Fallback simulasi (" + e.getMessage() + ").");
        }
    }

    /**
     * Mengambil status transaksi dari API Midtrans (GET /v2/{order_id}/status).
     * Mengembalikan mis. "settlement", "capture", "pending", "expire", atau "unknown" bila gagal.
     */
    public String getTransactionStatus(String orderId) {
        if (!isLiveConfigured() || orderId == null || orderId.isBlank()) {
            return "unknown";
        }
        String base = production ? "https://api.midtrans.com" : "https://api.sandbox.midtrans.com";
        String auth = Base64.getEncoder().encodeToString((serverKey + ":").getBytes(StandardCharsets.UTF_8));
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(base + "/v2/" + orderId + "/status"))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .header("Authorization", "Basic " + auth)
                .GET()
                .build();
        try {
            HttpResponse<String> response = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10)).build()
                    .send(request, HttpResponse.BodyHandlers.ofString());
            Matcher m = Pattern.compile("\"transaction_status\"\\s*:\\s*\"([^\"]+)\"").matcher(response.body());
            return m.find() ? m.group(1) : "unknown";
        } catch (Exception e) {
            return "unknown";
        }
    }

    public static class SnapResult {
        private final String orderId;
        private final String snapToken;
        private final boolean simulated;
        private final String message;

        public SnapResult(String orderId, String snapToken, boolean simulated, String message) {
            this.orderId = orderId;
            this.snapToken = snapToken;
            this.simulated = simulated;
            this.message = message;
        }

        public String getOrderId() {
            return orderId;
        }

        public String getSnapToken() {
            return snapToken;
        }

        public boolean isSimulated() {
            return simulated;
        }

        public String getMessage() {
            return message;
        }
    }
}
