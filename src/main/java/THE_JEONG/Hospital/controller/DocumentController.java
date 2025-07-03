package THE_JEONG.Hospital.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DocumentController {

@GetMapping(value = "/document/issue")
    public String issue() {return "document/issue";}
}
