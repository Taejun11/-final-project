package THE_JEONG.Hospital.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller

public class IntroduceController {

    @GetMapping(value = "/guide/visit")
    public String map() {
        return "guide/visit";
    }

    @GetMapping(value = "/guide/parking")
    public String parking() { return "guide/parking"; }

    @GetMapping(value = "/guide/room")
    public String hospitalMap() { return "/guide/room"; }

    @GetMapping(value = "/about/greeting")
    public String doctorKingIntro() { return "/about/greeting"; }

    @GetMapping(value = "/about/org")
    public String organization() { return "/about/org"; }

    @GetMapping(value = "/about/history")
    public String history() { return "/about/history"; }

}
