package com.example.backend.config;

import com.github.dockerjava.api.command.CreateContainerCmd;
import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.HostConfig;
import com.github.dockerjava.api.model.PortBinding;
import com.github.dockerjava.api.model.Ports;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

import java.util.function.Consumer;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainerConfig {

    @Bean
    public GenericContainer<?> authServerContainer() {
        Consumer<CreateContainerCmd> cmd = e -> e.withHostConfig(
                new HostConfig().withPortBindings(
                        new PortBinding(Ports.Binding.bindPort(9000), new ExposedPort(9000))
                )
        );

        return new GenericContainer<>(DockerImageName.parse("auth-server:latest"))
                .withExposedPorts(9000)
                .withCreateContainerCmdModifier(cmd);
    }
}
