package io.github.artsobol.tasktimetrackerapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class TaskTimeTrackerApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskTimeTrackerApiApplication.class, args);
    }

}
