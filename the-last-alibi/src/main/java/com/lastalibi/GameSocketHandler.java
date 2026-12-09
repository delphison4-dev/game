package com.lastalibi;

import com.fasterxml.jackson.databind.*;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.util.*;
import java.util.concurrent.*;

@Component
public class GameSocketHandler extends TextWebSocketHandler {
    private final RoomService rooms;
    private final ObjectMapper mapper=new ObjectMapper();
    private final Map<String,Set<WebSocketSession>> connections=new ConcurrentHashMap<>();
    public GameSocketHandler(RoomService rooms){this.rooms=rooms;}

    @Override public void afterConnectionEstablished(WebSocketSession session) {
        String code=code(session); connections.computeIfAbsent(code,k->ConcurrentHashMap.newKeySet()).add(session);
        try { GameRoom r=rooms.get(code); send(session,Map.of("type","state","room",rooms.snapshot(r,userId(session)))); broadcast(r); }
        catch(Exception ignored){}
    }
    @Override protected void handleTextMessage(WebSocketSession session,TextMessage message) {
        try {
            String code=code(session); GameRoom r=rooms.get(code); String uid=userId(session);
            if(!r.players.containsKey(uid)) { send(session,Map.of("type","error","message","Join this room first.")); return; }
            JsonNode n=mapper.readTree(message.getPayload());
            if("chat".equals(n.path("type").asText())){
                String text=n.path("text").asText("").trim();
                if(text.isEmpty()||text.length()>300) return;
                Map<String,Object> msg=Map.of("type","chat","name",String.valueOf(session.getAttributes().getOrDefault("name","Player")),
                    "text",text,"time",System.currentTimeMillis());
                r.messages.add(msg); if(r.messages.size()>80) r.messages.remove(0);
                broadcastMessage(code,msg);
            } else if("ping".equals(n.path("type").asText())) send(session,Map.of("type","pong"));
        } catch(Exception e){try{send(session,Map.of("type","error","message","Could not process message."));}catch(Exception ignored){}}
    }
    @Override public void afterConnectionClosed(WebSocketSession s,CloseStatus status) {
        String c=code(s); Set<WebSocketSession> set=connections.get(c); if(set!=null)set.remove(s);
    }
    public void broadcast(GameRoom r){
        Map<String,Object> packet=Map.of("type","state","room",rooms.snapshot(r,r.hostId));
        for(WebSocketSession s:connections.getOrDefault(r.code,Set.of())) try{
            String id=userId(s); send(s,Map.of("type","state","room",rooms.snapshot(r,id)));
        }catch(Exception ignored){}
    }
    private void broadcastMessage(String code,Map<String,Object> msg){
        for(WebSocketSession s:connections.getOrDefault(code,Set.of())) try{send(s,msg);}catch(Exception ignored){}
    }
    private void send(WebSocketSession s,Object o)throws Exception{if(s.isOpen())s.sendMessage(new TextMessage(mapper.writeValueAsString(o)));}
    private String code(WebSocketSession s){String p=s.getUri().getPath();return p.substring(p.lastIndexOf('/')+1).toUpperCase(Locale.ROOT);}
    private String userId(WebSocketSession s){Object v=s.getAttributes().get("userId"); return v==null?"":v.toString();}
}
