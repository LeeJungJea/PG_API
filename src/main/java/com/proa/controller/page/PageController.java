package com.proa.controller.page;

import com.proa.service.SampleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

@Controller
public class PageController {


    @Autowired
    private SampleService sampleService;
    @GetMapping("/")
    public String base(Model model) {
        model.addAttribute("param1", "value1");
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginForm(Model model) {
        model.addAttribute("param1", "value1");
        Map<String, Object> param = new HashMap<>();
        param.put("admin_id","onestar");
        param = sampleService.selectSample(param);
        System.out.println(param.toString());
        return "login/login";
    }
    @GetMapping("/home")
    public String home(Model model) {
        model.addAttribute("param1", "value1");
        return "home";
    }
    @GetMapping("/sub")
    public String sub(Model model) {
        model.addAttribute("param1", "value1");
        return "sub/sub";
    }

    @GetMapping("/serviceList")
    public String serviceList(Model model) {
        Map<String, Object> param = new HashMap<>();
        param.put("admin_id","onestar");
        List<Map<String, Object>> list = sampleService.serviceList(param);
        //System.out.println(list.toString());
        model.addAttribute("serviceList", list);
        return "sub/serviceList";
    }
    @GetMapping("/actionList")
    public String actionList(Model model) {
        Map<String, Object> param = new HashMap<>();
        param.put("admin_id","onestar");
        List<Map<String, Object>> list = sampleService.actionList(param);
        //System.out.println(list.toString());
        model.addAttribute("actionList", list);
        return "sub/actionList";
    }
    @GetMapping("/eventList")
    public String eventList(Model model) {
        Map<String, Object> param = new HashMap<>();
        param.put("admin_id","onestar");
        List<Map<String, Object>> list = sampleService.eventList(param);
        model.addAttribute("eventList", list);
        return "sub/eventList";
    }
    @GetMapping("/serviceMonitor")
    public String serviceMonitor(Model model) {
        Map<String, Object> param = new HashMap<>();
        param.put("admin_id","onestar");
        List<Map<String, Object>> list = sampleService.actionList(param);
        model.addAttribute("actionList", list);
        return "sub/serviceMonitor";
    }
    @GetMapping("/actionMonitor")
    public String actionMonitor(Model model) {
        model.addAttribute("param1", "value1");
        return "sub/actionMonitor";
    }
    @PostMapping("/getSvcLimitCnt")
    public ResponseEntity<Map<String, Object>> getSvcLimitCnt(@RequestBody Map<String, Object> requestBody) {
        Map<String, Object> param = new HashMap<>();
        param.put("ser_id", requestBody.get("ser_id"));
        param.put("act_id", requestBody.get("act_id"));

        Map<String, Object> result = new HashMap<>();
        result = sampleService.getSvcLimitCnt(param);
        // null 체크 후 초기화
        if (result == null) {
            result = new HashMap<>();
            result.put("resultCode", "1000");
            result.put("resultMsg","실패 : 결과값 없음");
        } else {
            result.put("resultCode", "0000");
            result.put("resultMsg","성공");
        }
        return ResponseEntity.ok(result);
    }
    @PostMapping("/updateEventStatus")
    public ResponseEntity<String> updateEventStatus(@RequestBody Map<String, Object> requestBody) {
        String act_id = requestBody.get("act_id").toString();
        String act_status = requestBody.get("act_status").toString();

        Map<String, Object> param = new HashMap<>();
        param.put("act_id", act_id);
        param.put("act_status", act_status);
        sampleService.updateEventStatus(param);
        return ResponseEntity.ok("종료 EVT ID: " + act_id);
    }

    @PostMapping("/actionDetail")
    public String actionDetail(HttpServletRequest request, Model model) {
        String act_id = request.getParameter("param_act_id");
        String ser_id = request.getParameter("param_ser_id");
        System.out.println(act_id);
        System.out.println(ser_id);

        Map<String, Object> param = new HashMap<>();
        param.put("act_id",act_id);
        param.put("ser_id",ser_id);
        List<Map<String, Object>> list = sampleService.actionList(param);
        System.out.println(list.toString());
        model.addAttribute("actionDetail", list);
        //Map<String, Object> param = new HashMap<>();
        //param.put("act_id", act_id);
        //param.put("act_status", act_status);
        //sampleService.updateEventStatus(param);
        return "sub/actionDetail";
    }

    @PostMapping("/actionModify")
    public String actionModify(HttpServletRequest request, Model model) {
        String sel_status = request.getParameter("sel_status");
        int act_limit_cnt = Integer.parseInt(request.getParameter("act_limit_cnt"));
        String act_id = request.getParameter("act_id");
        String ser_id = request.getParameter("ser_id");
        System.out.println(sel_status);
        System.out.println(act_limit_cnt);
        System.out.println(act_id);
        System.out.println(ser_id);

        Map<String, Object> param = new HashMap<>();
        param.put("act_status",sel_status);
        param.put("act_limit_cnt",act_limit_cnt);
        param.put("act_id",act_id);
        param.put("ser_id",ser_id);
        sampleService.updateActionDetail(param);
        return  "redirect:/actionList";
    }
    @GetMapping("/actionRegister")
    public String actionRegister(Model model) {
        return "sub/actionDetail";
    }
}
