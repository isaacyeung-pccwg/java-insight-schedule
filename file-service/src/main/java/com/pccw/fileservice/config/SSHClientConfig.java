package com.pccw.fileservice.config;

import java.io.File;
import java.io.IOException;
import javax.annotation.PostConstruct;
import net.schmizz.sshj.SSHClient;
import net.schmizz.sshj.userauth.keyprovider.KeyFormat;
import net.schmizz.sshj.userauth.keyprovider.KeyProvider;
import net.schmizz.sshj.userauth.keyprovider.KeyProviderUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Scope;

@Configuration
@Profile({"!default"})
public class SSHClientConfig {

  private Logger log = LoggerFactory.getLogger(getClass());

  @Value("${baml.host}")
  private String host;

  @Value("${baml.username}")
  private String username;

  @Value("${baml.private.key.location}")
  private String privateKeyPath;

  @Value("${baml.private.key.passphrase}")
  private String passphrase;

  @Value("${baml.known.hosts.location}")
  private String knownHosts;

  @PostConstruct
  public void init() throws IOException {
    final KeyFormat format = KeyProviderUtil.detectKeyFileFormat(new File(privateKeyPath));
    if (log.isDebugEnabled()) {
      log.debug("Detected key format {}", format.name());
    }
  }

  @Bean
  @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
  public SSHClient sshClient() {
    SSHClient sshClient = new SSHClient(); // NOSONAR

    try {
      sshClient.loadKnownHosts(new File(knownHosts));
      sshClient.connect(host);

      KeyProvider keyProvider = sshClient.loadKeys(privateKeyPath, passphrase);

      sshClient.authPublickey(username, keyProvider);

      log.info("Connected to {} with user {}", host, username);
    } catch (IOException e) {
      log.error("Error occurred while connecting to remote server: {} ", e.getMessage(), e);
    }

    return sshClient;
  }
}
