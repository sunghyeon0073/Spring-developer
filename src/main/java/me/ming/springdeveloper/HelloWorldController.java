package me.ming.springdeveloper;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloWorldController {
    @GetMapping("/testt")
    public String hello() {
        return "Hello World";
    }
    // https://localhost:8080/student?firstName=Minseo&lastName=Lim
    @GetMapping("/student")
    public Student getStudent(@RequestParam("firstName") String firstName, @RequestParam("lastName") String lastName) {
        return new Student(firstName, lastName);
    }

    //http://localhost:8080/student/student/Minseo/Lim
    @GetMapping("/student/{firstName}/{lastName}")
    public Student getStudent2(@PathVariable String firstName,@PathVariable String lastName){
        return new Student(firstName, lastName);
    }

    // http://localhost:8080/hello?name=민서
    @GetMapping("/hello1")
    public String helloName(@RequestParam("name") String name) {
        return "반갑습니다, " + name + "님!";
    }
}