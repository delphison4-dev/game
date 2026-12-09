package com.lastalibi;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {
    private final RoomService service;
    private final GameSocketHandler sockets;
    public RoomController(RoomService service, GameSocketHandler sockets){this.service=service;this.sockets=sockets;}

    private String uid(HttpSession s){ Object id=s.getAttribute("userId"); if(id==null) throw new IllegalStateException("Please sign in first."); return id.toString(); }
    private String uname(HttpSession s){return String.valueOf(s.getAttribute("name"));}

    @PostMapping public Map<String,Object> create(HttpSession s){
        GameRoom r=service.create(uid(s),uname(s));
        return Map.of("room",service.snapshot(r,uid(s)),"invitePath","/room/"+r.code);
    }
    @PostMapping("/{code}/join") public Map<String,Object> join(@PathVariable String code,HttpSession s){
        GameRoom r=service.join(code,uid(s),uname(s)); sockets.broadcast(r);
        return service.snapshot(r,uid(s));
    }
    @GetMapping("/{code}") public Map<String,Object> get(@PathVariable String code,HttpSession s){
        GameRoom r=service.get(code); if(!r.players.containsKey(uid(s))) throw new IllegalArgumentException("Join this room first.");
        return service.snapshot(r,uid(s));
    }
    @PostMapping("/{code}/start") public Map<String,Object> start(@PathVariable String code,HttpSession s){
        GameRoom r=service.get(code); if(!r.hostId.equals(uid(s))) throw new IllegalArgumentException("Only the host can start.");
        service.start(r); sockets.broadcast(r); return service.snapshot(r,uid(s));
    }
    @PostMapping("/{code}/vote") public Map<String,Object> vote(@PathVariable String code,@RequestBody Map<String,String> b,HttpSession s){
        GameRoom r=service.get(code); service.vote(r,uid(s),b.get("target")); sockets.broadcast(r); return service.snapshot(r,uid(s));
    }
    @ExceptionHandler(Exception.class) @ResponseStatus(org.springframework.http.HttpStatus.BAD_REQUEST)
    public Map<String,String> error(Exception e){return Map.of("error",e.getMessage()==null?"Request failed":e.getMessage());}
}
