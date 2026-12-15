package com.sprint.mission.discodeit.controller;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

@Controller
public class HelloController {

    // 경로가 /hello이고 메서드가 GET인 요청을 이 메서드에 연결합니다.
    @RequestMapping(path = "/hello", method = RequestMethod.GET)
    @ResponseBody
    public String hello() {
        // 이 문자열이 응답 본문이 됩니다(Content-Type: text/plain).
        return "Hello, discodeit!";
    }

    // 경로가 /hello/json이고 메서드가 GET인 요청을 이 메서드에 연결합니다.
    @RequestMapping(path = "/hello/json", method = RequestMethod.GET)
    // 반환한 Map을 HttpMessageConverter가 JSON으로 바꿔 응답 본문에 씁니다.
    @ResponseBody
    public Map<String, String> helloJson() {
        // 키가 message, 값이 "Hello, discodeit!"인 Map입니다. JSON에서 키는 필드 이름이 됩니다.
        return Map.of("message", "Hello, discodeit!");
    }
}
