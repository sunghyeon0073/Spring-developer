package me.ming.springdeveloper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
// 모든 메소드가 데이터를 리턴한다
//@Controller, 기본적으로 메서드 리턴하는 것이 HTML파일 이름이다
public class
TestController {
    @Autowired
    private TestService testService;

    @GetMapping("/test")
//    @ResponseBody
    public ResponseEntity<List<Member>> getAllMembers(){
        return ResponseEntity.ok(testService.getAllMembers());
    }

    @PostMapping("/test")
    public ResponseEntity<Member> createMember(@RequestBody Member member) {
        return ResponseEntity.ok(testService.saveMember(member));
    }
    @GetMapping("/hello")
    public String hello() {
        return "Hello World";
    }
}
