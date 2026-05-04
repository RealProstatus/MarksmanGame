package org.example.marksmangame.net.protocol;

public class LeaderboardEntry {
    private String name;
    private int wins;
    public LeaderboardEntry() {}
    public LeaderboardEntry(String name, int wins) { this.name = name; this.wins = wins; }
    public String getName() { return name; }
    public int getWins() { return wins; }
}
