package com.bmi.bot.core.integration.cardworks;

import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.util.Properties;

@Slf4j
@Service
public class SftpService {

	public void upload(String host, int port, String username, String privateKeyPath, String remoteDir, String filename, byte[] data) {
		com.jcraft.jsch.Session session = null;
		ChannelSftp sftp = null;
		try {
			JSch jsch = new JSch();
			jsch.addIdentity(privateKeyPath);
			session = jsch.getSession(username, host, port);
			Properties config = new Properties();
			config.put("StrictHostKeyChecking", "no");
			session.setConfig(config);
			session.connect(15000);
			sftp = (ChannelSftp) session.openChannel("sftp");
			sftp.connect(15000);
			sftp.cd(remoteDir);
			sftp.put(new ByteArrayInputStream(data), filename);
			log.info("Uploaded {} to {}/{}", filename, host, remoteDir);
		} catch (Exception ex) {
			log.error("SFTP upload failed: {}", ex.getMessage());
			throw new IllegalStateException("SFTP upload failed", ex);
		} finally {
			if (sftp != null && sftp.isConnected()) sftp.disconnect();
			if (session != null && session.isConnected()) session.disconnect();
		}
	}

	public byte[] download(String host, int port, String username, String privateKeyPath, String remoteDir, String filename) {
		com.jcraft.jsch.Session session = null;
		ChannelSftp sftp = null;
		try {
			JSch jsch = new JSch();
			jsch.addIdentity(privateKeyPath);
			session = jsch.getSession(username, host, port);
			Properties config = new Properties();
			config.put("StrictHostKeyChecking", "no");
			session.setConfig(config);
			session.connect(15000);
			sftp = (ChannelSftp) session.openChannel("sftp");
			sftp.connect(15000);
			sftp.cd(remoteDir);
			var baos = new java.io.ByteArrayOutputStream();
			sftp.get(filename, baos);
			log.info("Downloaded {} from {}/{}", filename, host, remoteDir);
			return baos.toByteArray();
		} catch (Exception ex) {
			log.error("SFTP download failed: {}", ex.getMessage());
			throw new IllegalStateException("SFTP download failed", ex);
		} finally {
			if (sftp != null && sftp.isConnected()) sftp.disconnect();
			if (session != null && session.isConnected()) session.disconnect();
		}
	}
}


