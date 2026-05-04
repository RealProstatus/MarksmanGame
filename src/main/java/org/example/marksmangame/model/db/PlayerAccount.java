package org.example.marksmangame.model.db;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "players")
public class PlayerAccount {
    @Id
    @Column(name = "name", unique = true, nullable = false)
    private String name;

    @Column(name = "wins")
    private int wins;

    public PlayerAccount() {}

    public PlayerAccount(String name, int wins) {
        this.name = name;
        this.wins = wins;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getWins() { return wins; }
    public void setWins(int wins) { this.wins = wins; }
}
