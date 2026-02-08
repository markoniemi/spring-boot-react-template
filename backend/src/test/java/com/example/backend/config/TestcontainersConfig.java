package com.example.backend.config;

import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.HostConfig;
import com.github.dockerjava.api.model.PortBinding;
import com.github.dockerjava.api.model.Ports;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.output.Slf4jLogConsumer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfig {

    private static final Logger log = LoggerFactory.getLogger(TestcontainersConfig.class);

    @Bean
    public GenericContainer<?> authorizationServerContainer() {
        GenericContainer<?> authorizationServer = new GenericContainer<>(DockerImageName.parse("auth-server:latest"))
                .withExposedPorts(9000)
                .withLogConsumer(new Slf4jLogConsumer(log))
                .withCreateContainerCmdModifier(cmd -> cmd.withHostConfig(
                        new HostConfig().withPortBindings(new PortBinding(Ports.Binding.bindPort(9000), new ExposedPort(9000)))
                ))
                .waitingFor(Wait.forHttp("/.well-known/openid-configuration").forStatusCode(200));
        
        authorizationServer.start();
        return authorizationServer;
    }
}
