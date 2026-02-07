package com.example.backend.config;

import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.HostConfig;
import com.github.dockerjava.api.model.PortBinding;
import com.github.dockerjava.api.model.Ports;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.output.Slf4jLogConsumer;
import org.testcontainers.containers.wait.strategy.Wait;

@TestConfiguration(proxyBeanMethods = false)
@Slf4j
public class TestcontainersConfig {
  @Bean
  GenericContainer<?> authorizationServerContainer() {
    GenericContainer<?> authorizationServer =
            new GenericContainer<>("auth-server:latest")
                    .withExposedPorts(9000)
                    .withLogConsumer(new Slf4jLogConsumer(log))
                    .withCreateContainerCmdModifier(cmd -> cmd.withHostConfig(createPortBindings()));
    authorizationServer.waitingFor(Wait.forHttp("/.well-known/openid-configuration"));
    authorizationServer.start();
    return authorizationServer;
  }

  private HostConfig createPortBindings() {
    return new HostConfig()
            .withPortBindings(new PortBinding(Ports.Binding.bindPort(9000), new ExposedPort(9000)));
  }
}
