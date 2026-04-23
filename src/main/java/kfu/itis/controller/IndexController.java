package kfu.itis.controller;

import kfu.itis.aop.Loggable;
import kfu.itis.aop.Metric;
import kfu.itis.aop.Benchmark;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IndexController {

    @Loggable
    @Metric
    @Benchmark
    @GetMapping(value = "index")
    public String index() {
        return "index";
    }
}