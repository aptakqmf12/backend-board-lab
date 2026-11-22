package com.example.backend.health;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// 이 클래스는 HTTP 요청을 받는 곳이고, 메서드가 돌려준 값을 그대로 응답 본문으로 보낸다
@RestController
public class HealthController {
    // GET 방식으로 이 주소에 요청이 오면 아래 메서드를 실행해요. 라우터에 경로를 등록하는 것과 같아요.
    @GetMapping("/api/health")
    public String health(){
        return "OK 땡큐";
    }
}
