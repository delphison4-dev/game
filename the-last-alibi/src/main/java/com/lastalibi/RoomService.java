package com.lastalibi;

import org.springframework.stereotype.Service;
import java.security.SecureRandom;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RoomService {
    private final Map<String,GameRoom> rooms = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    public synchronized GameRoom create(String userId, String name) {
        String code;
        do { StringBuilder b=new StringBuilder(); for(int i=0;i<6;i++) b.append(CHARS.charAt(random.nextInt(CHARS.length()))); code=b.toString(); }
        while(rooms.containsKey(code));
        GameRoom.Player p=new GameRoom.Player(userId,name,true);
        GameRoom room=new GameRoom(code,p); rooms.put(code,room); return room;
    }
    public GameRoom join(String code, String userId, String name) {
        GameRoom r=get(code);
        if(r.players.size()>=10 && !r.players.containsKey(userId)) throw new IllegalArgumentException("Room is full (10 players maximum).");
        r.players.putIfAbsent(userId,new GameRoom.Player(userId,name,false)); return r;
    }
    public GameRoom get(String code) {
        GameRoom r=rooms.get(code.toUpperCase(Locale.ROOT));
        if(r==null) throw new IllegalArgumentException("Room not found. Check the invitation link.");
        return r;
    }
    public Map<String,Object> snapshot(GameRoom r, String viewerId) {
        Map<String,Object> m=new LinkedHashMap<>();
        m.put("code",r.code); m.put("phase",r.phase); m.put("story",r.story); m.put("mystery",r.mystery);
        m.put("players",r.players.values().stream().map(p -> Map.of("id",p.id,"name",p.name,"host",p.host)).toList());
        m.put("host",r.hostId.equals(viewerId)); m.put("playerCount",r.players.size());
        if(r.roles.containsKey(viewerId)) { m.put("role",r.roles.get(viewerId)); m.put("clues",r.clues.getOrDefault(viewerId,List.of())); }
        if(r.phase.equals("RESULTS")) m.put("solution",r.solution);
        m.put("voteCount",r.votes.size());
        return m;
    }
    public synchronized Map<String,Object> start(GameRoom r) {
        if(r.players.size()<3) throw new IllegalArgumentException("At least 3 players are needed to start.");
        List<GameRoom.Player> ps=new ArrayList<>(r.players.values()); Collections.shuffle(ps,random);
        r.roles.clear(); r.clues.clear(); r.votes.clear(); r.messages.clear();
        String[] roleNames={"THE CURATOR","THE WITNESS","THE INVESTIGATOR","THE VISITOR","THE NIGHT GUARD","THE RESTORER","THE JOURNALIST","THE GUEST","THE ARCHIVIST","THE ART DEALER"};
        String[] cluePool={
          "You noticed a faint smell of fresh paint near the east hallway.",
          "The gallery clock stopped at exactly 9:00 PM.",
          "You heard a trolley rolling shortly before the blackout.",
          "A window was found open, although it had rained earlier.",
          "The security log shows a badge used twice in one minute.",
          "Someone asked where the emergency lights were kept.",
          "A small patch of the display wall looks cleaner than the rest.",
          "The night guard says the alarm never sounded."
        };
        for(int i=0;i<ps.size();i++){
            GameRoom.Player p=ps.get(i); r.roles.put(p.id,roleNames[i]);
            List<String> c=new ArrayList<>(); c.add(cluePool[i%cluePool.length]);
            c.add(cluePool[(i+3)%cluePool.length]); r.clues.put(p.id,c);
        }
        r.phase="INVESTIGATION";
        return snapshot(r, r.hostId);
    }
    public synchronized void vote(GameRoom r,String voter,String target) {
        if(!r.players.containsKey(target)) throw new IllegalArgumentException("That player is not in this room.");
        if(!r.players.containsKey(voter)) throw new IllegalArgumentException("Join the room before voting.");
        r.votes.put(voter,target);
        if(r.votes.size()>=r.players.size()) r.phase="RESULTS";
    }
    public Collection<GameRoom> all(){return rooms.values();}
}
