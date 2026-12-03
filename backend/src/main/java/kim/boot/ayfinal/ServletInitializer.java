package kim.boot.ayfinal;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

// 외부 Tomcat에서 WAR 파일로 Spring Boot 애플리케이션을 실행할 수 있도록 지원
public class ServletInitializer extends SpringBootServletInitializer {

    // 부모 클래스의 configure() 메서드를 재정의
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        // Spring Boot 애플리케이션의 시작 클래스를 지정
        return application.sources(AyfinalApplication.class);
    }
}
