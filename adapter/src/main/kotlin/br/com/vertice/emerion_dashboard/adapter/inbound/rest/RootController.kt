package br.com.vertice.emerion_dashboard.adapter.inbound.rest

import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.servlet.view.RedirectView

@Controller
class RootController {

    @GetMapping("/", produces = ["text/html"])
    fun redirectToSwagger(): RedirectView = RedirectView("/swagger-ui/index.html")
}
