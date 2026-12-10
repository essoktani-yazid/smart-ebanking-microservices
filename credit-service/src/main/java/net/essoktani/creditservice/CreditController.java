package net.essoktani.creditservice;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/credits")
class CreditController {
    private final CreditService credits;

    CreditController(CreditService credits) {
        this.credits = credits;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    CreditRequest submit(@AuthenticationPrincipal Jwt user, @RequestBody CreditRequest.Submission input) {
        String username = user.getClaimAsString("preferred_username");
        return credits.submit(user.getSubject(), username == null ? user.getSubject() : username,
                CreditRequest.Channel.ANGULAR, input);
    }

    @GetMapping
    List<CreditRequest> own(@AuthenticationPrincipal Jwt user) {
        return credits.findOwn(user.getSubject());
    }

    @GetMapping("/{reference}")
    CreditRequest own(@AuthenticationPrincipal Jwt user, @PathVariable UUID reference) {
        return credits.findOwn(user.getSubject(), reference);
    }

    @GetMapping("/advisor/dashboard")
    CreditService.Dashboard dashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return credits.dashboard(from, to);
    }

    @PostMapping("/advisor/{reference}/decision")
    CreditRequest decide(@AuthenticationPrincipal Jwt user, @PathVariable UUID reference,
                         @RequestBody CreditRequest.Decision input) {
        return credits.decide(reference, user.getSubject(), input);
    }
}
