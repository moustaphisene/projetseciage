package moustapha.nfsgroup.demosecuriteiage.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CardsController {

    @GetMapping("/myCards")
    public String SayHelloClass(){
        return "Voici les informations concernant votre card";
    }
}
