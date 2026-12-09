package com.lastalibi;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class GameRoom {
    public final String code;
    public final String hostId;
    public final Map<String, Player> players = new ConcurrentHashMap<>();
    public final List<Map<String,Object>> messages = Collections.synchronizedList(new ArrayList<>());
    public String phase = "LOBBY";
    public String mystery = "The Gallery Clock";
    public String story = "At 9:00 PM, the lights went out in the gallery. When they returned, a valuable painting was missing. Someone in this room knows more than they are saying.";
    public String solution = "The curator moved the painting before the blackout to protect it from a leaking ceiling. The misleading clue was the wet footprint.";
    public final Map<String,String> votes = new ConcurrentHashMap<>();
    public final Map<String,String> roles = new ConcurrentHashMap<>();
    public final Map<String,List<String>> clues = new ConcurrentHashMap<>();
    public final Set<String> ready = ConcurrentHashMap.newKeySet();

    public GameRoom(String code, Player host) {
        this.code = code; this.hostId = host.id; players.put(host.id, host);
    }
    public static class Player {
        public String id, name;
        public boolean host;
        public Player(String id, String name, boolean host) { this.id=id; this.name=name; this.host=host; }
    }
}
