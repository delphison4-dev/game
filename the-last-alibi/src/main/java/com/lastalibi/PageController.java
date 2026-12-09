package com.lastalibi;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class PageController {
    @GetMapping("/room/{code}")
    public String room(@PathVariable String code) {
        return "forward:/index.html";
    }
}
