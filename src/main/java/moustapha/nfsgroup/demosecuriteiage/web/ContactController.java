package moustapha.nfsgroup.demosecuriteiage.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ContactController {
    @GetMapping("/contact")
    public String SayHelloClass(){
        return "Voici les informations concernant vos messages";
    }
}
