package com.cdtu.ai.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/hello")
public class UserController {
    @GetMapping(value = "/message")
    public String message(){
        return "这时第一个Springboot3应用";
    }
}
