package THE_JEONG.Hospital.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller

public class IntroduceController {

    @GetMapping(value = "/guide/visit")
    public String map() {
        return "guide/visit";
    }

}
