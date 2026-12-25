package org.mydhr;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("org.mydhr.**.mapper")
public class FdeStarterApplication {

    public static void main(String[] args) {
        SpringApplication.run(FdeStarterApplication.class, args);
    }
}
