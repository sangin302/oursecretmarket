package com.a306.osm.global.config.h2;

import jakarta.annotation.PostConstruct;
import java.sql.SQLException;
import org.h2.tools.Server;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("dev")
public class H2TcpServerConfig {

    @PostConstruct
    public void startH2TcpServer() throws SQLException {
        Server.createTcpServer("-tcp", "-tcpAllowOthers", "-tcpPort", "9092").start();
        System.out.println("H2 TCP server started on port 9092");
    }
}
