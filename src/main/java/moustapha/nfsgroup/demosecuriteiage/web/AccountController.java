package moustapha.nfsgroup.demosecuriteiage.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccountController {

    @GetMapping("/myAccount")
    public String SayHelloClass(){
        return "Voici les informations concernant votre compte";
    }
}
