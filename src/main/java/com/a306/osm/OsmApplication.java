package com.a306.osm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class OsmApplication {

    public static void main(String[] args) {
        SpringApplication.run(OsmApplication.class, args);
    }

}
