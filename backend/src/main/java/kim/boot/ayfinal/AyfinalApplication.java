package kim.boot.ayfinal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Spring Boot의 시작 클래스를 지정하고 자동 설정 및 컴포넌트 스캔을 지원
@SpringBootApplication
public class AyfinalApplication {

    // Java 프로그램의 실행 시작점
    public static void main(String[] args) {

        // Spring 컨테이너 생성 및 Spring Boot 애플리케이션 실행
        SpringApplication.run(AyfinalApplication.class, args);
    }
}
