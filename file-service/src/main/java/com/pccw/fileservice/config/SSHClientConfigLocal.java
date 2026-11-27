package com.pccw.fileservice.config;

import java.io.File;
import java.io.IOException;
import net.schmizz.sshj.SSHClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Scope;

@Configuration
@Profile({"default"})
public class SSHClientConfigLocal {

  private Logger log = LoggerFactory.getLogger(getClass());

  @Value("${baml.host}")
  private String host;

  @Value("${baml.username}")
  private String username;

  @Value("${baml.password}")
  private String password;

  @Value("${baml.known.hosts.location}")
  private String knownHosts;

  @Bean
  @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
  public SSHClient sshClient() {
    SSHClient sshClient = new SSHClient(); // NOSONAR

    try {
      sshClient.loadKnownHosts(new File(knownHosts));
      sshClient.connect(host);
      sshClient.authPassword(username, password);
    } catch (IOException e) {
      log.error("Error occurred while connecting to remote server: {} ", e.getMessage(), e);
    }

    return sshClient;
  }
}
