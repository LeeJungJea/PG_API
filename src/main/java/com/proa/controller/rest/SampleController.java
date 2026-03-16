package com.proa.controller.rest;

import com.proa.service.SampleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/sample")
@RequiredArgsConstructor
public class SampleController {

    //private final SampleService sampleService;
    SampleService sampleService;

    @PostMapping("post-test")
    public ResponseEntity<Map<String, Object>> postApi(@RequestBody Map<String, Object> param) {
        sampleService.selectSample(param);
        return ResponseEntity.ok(param);
    }

    @GetMapping("get-test")
    public ResponseEntity<String> postApi(@RequestParam String param1) {
        return ResponseEntity.ok(param1);
    }
}
