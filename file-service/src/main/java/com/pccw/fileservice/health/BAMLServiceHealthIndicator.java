package com.pccw.fileservice.health;

import net.schmizz.sshj.SSHClient;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class BAMLServiceHealthIndicator implements HealthIndicator {

  @Autowired
  private ObjectFactory<SSHClient> sshClientObjectFactory;

  @Override
  public Health health() {
    /*
    try (SSHClient sshClient = sshClientObjectFactory.getObject()){
           if (!sshClient.isConnected() || !sshClient.isAuthenticated()) {
               return Health.down().build();
           }
           return Health.up().withDetail("address", sshClient.getRemoteAddress()).build();
       } catch (IOException e) {
           return Health.down().build();
       } */
    return Health.up().build();
  }
}
