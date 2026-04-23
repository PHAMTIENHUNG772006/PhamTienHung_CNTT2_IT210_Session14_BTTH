package com.re.session14_btth.service;


import com.re.session14_btth.model.TransactionHistory;
import com.re.session14_btth.model.Wallet;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;



public class WalletService {
    private static final SessionFactory factory = new Configuration().configure().buildSessionFactory();

    public void rechargeMoney(Long walletId, Double amount) {
        Transaction tx = null;
        try (Session session = factory.openSession()) {
            tx = session.beginTransaction();

            Wallet w1 = session.find(Wallet.class, walletId);
            System.out.println("Lần 1: " + w1.getOwnerName());


            Wallet w2 = session.find(Wallet.class, walletId);
            System.out.println("Lần 2: " + w2.getOwnerName());

            w1.setBalance(w1.getBalance() + amount);

            TransactionHistory history = new TransactionHistory();
            history.setAmount(amount);
            history.setDescription("Nạp tiền vào tài khoản");
            history.setWallet(w1);

            session.merge(history);
            tx.commit();
            System.out.println("Nạp tiền thành công!");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public void transferMoney(Long fromId, Long toId, Double amount) {
        Transaction tx = null;
        try (Session session = factory.openSession()) {
            tx = session.beginTransaction();

            Wallet from = session.find(Wallet.class, fromId);
            Wallet to = session.find(Wallet.class, toId);

            from.setBalance(from.getBalance() - amount);
            session.merge(from);

            if (true) throw new RuntimeException("Hệ thống gặp sự cố bất ngờ!");

            to.setBalance(to.getBalance() + amount);
            session.merge(to);

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("Đã xảy ra lỗi: " + e.getMessage() + ". Giao dịch đã Rollback.");
        }
    }


    public void showWalletInfo(Long walletId) {
        try (Session session = factory.openSession()) {

            String hql = "SELECT w FROM Wallet w LEFT JOIN FETCH w.histories WHERE w.id = :id";
            Query<Wallet> query = session.createQuery(hql, Wallet.class);
            query.setParameter("id", walletId);

            Wallet wallet = query.uniqueResult();
            session.close();

            System.out.println("Chủ ví: " + wallet.getOwnerName());
            System.out.println("Số dư: " + wallet.getBalance());
            System.out.println("Số lượng giao dịch: " + wallet.getHistories().size());
        }
    }
}
