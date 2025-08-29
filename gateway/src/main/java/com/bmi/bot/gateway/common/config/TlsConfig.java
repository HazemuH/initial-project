package com.bmi.bot.gateway.common.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactoryBuilder;
import org.apache.hc.client5.http.ssl.DefaultHostnameVerifier;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.apache.hc.core5.ssl.TrustStrategy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import java.security.cert.X509Certificate;
import java.time.Duration;

/**
 * TLS Configuration for secure network communication
 * Provides different configurations for production and development
 */
@Slf4j
@Configuration
public class TlsConfig {
	
	@Value("${security.tls.protocols:TLSv1.2,TLSv1.3}")
	private String[] tlsProtocols;
	
	@Value("${security.tls.ciphers:}")
	private String[] tlsCiphers;
	
	@Value("${security.tls.verify-hostname:true}")
	private boolean verifyHostname;
	
	@Value("${security.tls.certificate-pinning.enabled:false}")
	private boolean certificatePinningEnabled;
	
	@Value("${security.tls.certificate-pinning.pins:}")
	private String[] certificatePins;
	
	@Bean(destroyMethod = "close")
	@Profile("!dev & !test")
	public CloseableHttpClient secureHttpClient() throws Exception {
		SSLContext sslContext = SSLContextBuilder.create()
			.setProtocol("TLS")
			.build();
		SSLConnectionSocketFactory sslSocketFactory = SSLConnectionSocketFactoryBuilder.create()
			.setSslContext(sslContext)
			.setTlsVersions(tlsProtocols)
			.setCiphers(tlsCiphers)
			.setHostnameVerifier(verifyHostname ? new DefaultHostnameVerifier() : (hostname, session) -> true)
			.build();
		PoolingHttpClientConnectionManager connectionManager = PoolingHttpClientConnectionManagerBuilder.create()
			.setSSLSocketFactory(sslSocketFactory)
			.setMaxConnTotal(100)
			.setMaxConnPerRoute(20)
			.build();
		return HttpClients.custom().setConnectionManager(connectionManager).build();
	}
	
	@Bean
	@Profile("!dev & !test")
	public RestTemplate secureRestTemplate(RestTemplateBuilder builder, CloseableHttpClient secureHttpClient) {
		log.info("Configuring production RestTemplate with strict TLS settings");
		HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(secureHttpClient);
		requestFactory.setConnectTimeout(Duration.ofSeconds(5));
		requestFactory.setConnectionRequestTimeout(Duration.ofSeconds(30));
		return builder.requestFactory(() -> requestFactory).build();
	}
	
	@Bean(destroyMethod = "close")
	@Profile("dev | test")
	public CloseableHttpClient devHttpClient() throws Exception {
		TrustStrategy acceptingTrustStrategy = (X509Certificate[] chain, String authType) -> true;
		SSLContext sslContext = SSLContextBuilder.create().loadTrustMaterial(null, acceptingTrustStrategy).build();
		HostnameVerifier allowAllHosts = (hostname, session) -> true;
		SSLConnectionSocketFactory sslSocketFactory = SSLConnectionSocketFactoryBuilder.create()
			.setSslContext(sslContext)
			.setHostnameVerifier(allowAllHosts)
			.build();
		PoolingHttpClientConnectionManager connectionManager = PoolingHttpClientConnectionManagerBuilder.create()
			.setSSLSocketFactory(sslSocketFactory)
			.build();
		return HttpClients.custom().setConnectionManager(connectionManager).build();
	}
	
	@Bean
	@Profile("dev | test")
	public RestTemplate devRestTemplate(RestTemplateBuilder builder, CloseableHttpClient devHttpClient) {
		log.warn("Configuring development RestTemplate with relaxed TLS settings - NOT FOR PRODUCTION!");
		HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(devHttpClient);
		requestFactory.setConnectTimeout(Duration.ofSeconds(5));
		requestFactory.setConnectionRequestTimeout(Duration.ofSeconds(30));
		return builder.requestFactory(() -> requestFactory).build();
	}
	
	@Bean
	public CertificatePinningValidator certificatePinningValidator() {
		return new CertificatePinningValidator(certificatePinningEnabled, certificatePins);
	}
	
	public static class CertificatePinningValidator {
		private final boolean enabled;
		private final String[] pins;
		
		public CertificatePinningValidator(boolean enabled, String[] pins) {
			this.enabled = enabled;
			this.pins = pins;
		}
		
		public boolean validateCertificate(X509Certificate certificate) {
			if (!enabled) {
				return true;
			}
			String fingerprint = calculateFingerprint(certificate);
			for (String pin : pins) {
				if (pin.equals(fingerprint)) {
					return true;
				}
			}
			log.error("Certificate pinning validation failed for: {}", certificate.getSubjectDN());
			return false;
		}
		
		private String calculateFingerprint(X509Certificate certificate) {
			try {
				return certificate.getSerialNumber().toString();
			} catch (Exception e) {
				log.error("Failed to calculate certificate fingerprint", e);
				return "";
			}
		}
	}
} 