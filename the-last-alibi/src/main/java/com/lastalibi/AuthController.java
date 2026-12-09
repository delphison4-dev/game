package com.lastalibi;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import java.util.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Value("${app.google.client-id:}") private String googleClientId;

    @PostMapping("/guest")
    public Map<String,Object> guest(@RequestBody Map<String,String> body, HttpSession session) {
        String name=clean(body.getOrDefault("name","Guest"));
        String id="guest-"+UUID.randomUUID();
        session.setAttribute("userId",id); session.setAttribute("name",name);
        return Map.of("id",id,"name",name,"mode","guest");
    }

    @PostMapping("/google")
    public Map<String,Object> google(@RequestBody Map<String,String> body, HttpSession session) {
        if(googleClientId==null || googleClientId.isBlank()) throw new IllegalStateException("Google sign-in is not configured yet. Set GOOGLE_CLIENT_ID and restart the server.");
        String credential=body.get("credential");
        if(credential==null || credential.isBlank()) throw new IllegalArgumentException("Missing Google credential.");
        Map<?,?> claims=RestClient.create().get()
            .uri("https://oauth2.googleapis.com/tokeninfo?id_token={token}",credential)
            .retrieve().body(Map.class);
        if(claims==null || !googleClientId.equals(claims.get("aud"))) throw new IllegalArgumentException("Google sign-in verification failed.");
        String id=String.valueOf(claims.get("sub"));
        String name=clean(String.valueOf(claims.containsKey("name") ? claims.get("name") : "Player"));
        session.setAttribute("userId",id); session.setAttribute("name",name);
        return Map.of("id",id,"name",name,"mode","google");
    }

    @GetMapping("/me")
    public Map<String,Object> me(HttpSession session) {
        Object id=session.getAttribute("userId");
        if(id==null) return Map.of("signedIn",false);
        return Map.of("signedIn",true,"id",id,"name",session.getAttribute("name"));
    }
    private String clean(String s) {
        String v=s==null?"Player":s.replaceAll("[<>\\p{Cntrl}]","").trim();
        if(v.isBlank()) v="Player"; return v.substring(0,Math.min(v.length(),20));
    }
}
