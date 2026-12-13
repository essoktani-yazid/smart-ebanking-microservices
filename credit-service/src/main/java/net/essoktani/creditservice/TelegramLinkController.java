package net.essoktani.creditservice;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/credits/telegram")
class TelegramLinkController {
    private final TelegramLinks links;

    TelegramLinkController(TelegramLinks links) {
        this.links = links;
    }

    @GetMapping
    LinkStatus status(@AuthenticationPrincipal Jwt user) {
        return new LinkStatus(links.linked(user.getSubject()));
    }

    @PostMapping("/code")
    TelegramLinks.PairingCode issue(@AuthenticationPrincipal Jwt user) {
        String username = user.getClaimAsString("preferred_username");
        return links.issue(user.getSubject(), username == null ? user.getSubject() : username);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void unlink(@AuthenticationPrincipal Jwt user) {
        links.remove(user.getSubject());
    }

    record LinkStatus(boolean linked) {}
}
