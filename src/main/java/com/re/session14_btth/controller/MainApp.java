package com.re.session14_btth.controller;


import com.re.session14_btth.model.Wallet;
import com.re.session14_btth.service.WalletService;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class MainApp {
    public static void main(String[] args) {
        WalletService service = new WalletService();

        initData();

        service.rechargeMoney(1L, 500.0);

        service.transferMoney(1L, 2L, 200.0);

        service.showWalletInfo(1L);
    }

    private static void initData() {
        SessionFactory factory = new Configuration().configure().buildSessionFactory();
        try (Session session = factory.openSession()) {
            session.beginTransaction();

            Wallet w1 = new Wallet();
            w1.setOwnerName("Phạm Tiến Hưng");
            w1.setBalance(1000.0);

            Wallet w2 = new Wallet();
            w2.setOwnerName("Nguyễn Văn A");
            w2.setBalance(500.0);

            session.persist(w1);
            session.persist(w2);

            session.getTransaction().commit();
        }
    }
}