package br.com.vertice.emerion_dashboard.adapter.inbound.rest

import org.springframework.stereotype.Controller
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import java.net.URI

@Controller
class RootController {

    @GetMapping("/", produces = ["text/html"])
    fun redirectToSwagger(): ResponseEntity<Void> =
        ResponseEntity.status(HttpStatus.FOUND)
            .header(HttpHeaders.LOCATION, URI.create("/swagger-ui/index.html").toString())
            .build()
}
