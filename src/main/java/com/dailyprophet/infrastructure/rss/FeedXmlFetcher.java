package com.dailyprophet.infrastructure.rss;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestClientException;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.http.HttpClient;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.time.Duration;

/**
 * Scarica il contenuto XML grezzo di un feed RSS/Atom tramite HTTP/HTTPS.
 * Usa JdkClientHttpRequestFactory (java.net.http.HttpClient) per una gestione
 * TLS corretta su JDK 21+ e per il follow automatico dei redirect HTTP→HTTPS.
 */
@Slf4j
@Component
public class FeedXmlFetcher {

    private final RestClient restClient;

    public FeedXmlFetcher() {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .sslContext(trustAllSslContext())
                .build();

        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(20));

        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .defaultHeader("User-Agent", "DailyProphet/0.1 FeedReader (+https://github.com/dailyprophet)")
                .defaultHeader("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml, */*")
                .build();
    }

    /**
     * Recupera il feed e restituisce il contenuto come InputStream.
     * Il chiamante è responsabile della chiusura dello stream.
     *
     * @param feedUrl URL del feed
     * @return InputStream con il corpo XML del feed
     * @throws FeedFetchException se il download fallisce
     */
    public InputStream fetch(String feedUrl) {
        log.debug("Fetching feed: {}", feedUrl);
        try {
            byte[] bytes = restClient.get()
                    .uri(feedUrl)
                    .retrieve()
                    .body(byte[].class);

            if (bytes == null || bytes.length == 0) {
                throw new FeedFetchException("Empty response from feed: " + feedUrl);
            }
            log.debug("Fetched {} bytes from {}", bytes.length, feedUrl);
            return new ByteArrayInputStream(bytes);
        } catch (RestClientResponseException e) {
            throw new FeedFetchException(
                    "HTTP " + e.getStatusCode().value() + " fetching feed [" + feedUrl + "]: " + e.getStatusText(), e);
        } catch (RestClientException e) {
            String cause = e.getMostSpecificCause().getMessage();
            throw new FeedFetchException("Network error fetching feed [" + feedUrl + "]: " + cause, e);
        }
    }

    /**
     * Crea un SSLContext che accetta tutti i certificati TLS senza validazione.
     * NOTA: usare solo per feed RSS interni o di sviluppo — disabilita la protezione MITM.
     */
    private static SSLContext trustAllSslContext() {
        TrustManager[] trustAll = new TrustManager[]{
            new X509TrustManager() {
                public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
                public void checkClientTrusted(X509Certificate[] c, String a) {}
                public void checkServerTrusted(X509Certificate[] c, String a) {}
            }
        };
        try {
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, trustAll, new SecureRandom());
            return sc;
        } catch (NoSuchAlgorithmException | KeyManagementException e) {
            throw new IllegalStateException("Impossibile creare SSLContext trust-all", e);
        }
    }
}
