package edu.sm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.jasypt.encryption.pbe.StandardPBEStringEncryptor;

@SpringBootApplication
public class AiApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiApplication.class, args);
    }

    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public StandardPBEStringEncryptor standardPBEStringEncryptor() {
        StandardPBEStringEncryptor encryptor = new StandardPBEStringEncryptor();
        // 여기에 암호화에 필요한 설정 (예: 비밀번호, 알고리즘)을 추가해야 합니다.
        // 예: encryptor.setPassword("your_secret_key");
        // 예: encryptor.setAlgorithm("PBEWithMD5AndDES");
        return encryptor;
    }
}
