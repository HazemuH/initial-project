package com.biomedilab.core.sftp.impl;

import com.biomedilab.core.sftp.SftpService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SftpServiceImpl implements SftpService {

    @Value("${sftp.outbound.host:localhost}") private String host;
    @Value("${sftp.outbound.port:22}") private int port;
    @Value("${sftp.outbound.user:}") private String user;
    @Value("${sftp.outbound.key:}") private String key;

    @Override
    public void upload(String remotePath, InputStream content) {
        log.info("[sftp] upload -> {}:{} {}", host, port, remotePath);
        // TODO: implement SSHJ/JSCH
    }

    @Override
    public void download(String remotePath, OutputStream out) {
        log.info("[sftp] download -> {}:{} {}", host, port, remotePath);
        // TODO implement
    }

    @Override
    public List<String> list(String remoteDir) {
        log.info("[sftp] list -> {}:{} {}", host, port, remoteDir);
        return java.util.Collections.emptyList();
    }

    @Override
    public void delete(String remotePath) {
        log.info("[sftp] delete -> {}:{} {}", host, port, remotePath);
    }
}


