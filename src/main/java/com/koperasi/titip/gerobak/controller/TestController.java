package com.koperasi.titip.gerobak.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @PostMapping
    public String testPost(@RequestBody String simpleBody) {
        return "Received POST request with body: " + simpleBody;
    }

    @PostMapping("/simple-json")
    public String testSimpleJson(@RequestBody TestRequest request) {
        return "Received: " + request.name;
    }

    // Static inner class untuk request body
    public static class TestRequest {
        public String name;
        public Integer value;
    }
}