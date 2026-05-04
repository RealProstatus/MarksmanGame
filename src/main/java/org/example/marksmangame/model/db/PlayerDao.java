package org.example.marksmangame.model.db;

import org.example.marksmangame.net.protocol.LeaderboardEntry;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;
import java.util.stream.Collectors;

public class PlayerDao {
    public void getOrCreatePlayer(String name) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            PlayerAccount account = session.get(PlayerAccount.class, name);
            if (account == null) {
                session.persist(new PlayerAccount(name, 0));
            }
            tx.commit();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void addWin(String name) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            PlayerAccount account = session.get(PlayerAccount.class, name);
            if (account != null) {
                account.setWins(account.getWins() + 1);
                session.merge(account);
            }
            tx.commit();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public List<LeaderboardEntry> getLeaderboard() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM PlayerAccount ORDER BY wins DESC", PlayerAccount.class)
                    .getResultList().stream()
                    .map(a -> new LeaderboardEntry(a.getName(), a.getWins()))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }
}
