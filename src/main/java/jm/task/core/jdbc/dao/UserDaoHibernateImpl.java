package jm.task.core.jdbc.dao;

import jm.task.core.jdbc.model.User;
import jm.task.core.jdbc.util.Util;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

@FunctionalInterface
interface HibernateExecutor {
    void execute(Session session);
}

public class UserDaoHibernateImpl implements UserDao {
    public UserDaoHibernateImpl() {

    }


    @Override
    public void createUsersTable() {
        runTransaction("Не удалось создать таблицу", session -> {
            String sql = "CREATE TABLE IF NOT EXISTS users (id BIGINT PRIMARY KEY AUTO_INCREMENT, " +
                    "name VARCHAR(64) NOT NULL, " +
                    "last_name VARCHAR(64) NOT NULL, " +
                    "age TINYINT NOT NULL)";

            session.createNativeQuery(sql).executeUpdate();
        });
    }

    @Override
    public void dropUsersTable() {
        runTransaction("Не удалось удалить таблицу user", session -> {
            String sql = "DROP TABLE IF EXISTS users";

            session.createNativeQuery(sql).executeUpdate();
        });
    }

    @Override
    public void saveUser(String name, String lastName, byte age) {
        runTransaction("Не удалось сохранить пользователя", session -> {
            User user = new User(name, lastName, age);
            session.save(user);
        });
    }

    @Override
    public void removeUserById(long id) {
        runTransaction("Не удалось удалить пользователя по id", session -> {
            User user = session.get(User.class, id);

            if (user != null) {
                session.delete(user);
            }
        });
    }

    @Override
    public List<User> getAllUsers() {
        try (Session session = Util.getSessionFactory().openSession()) {
            return session.createQuery("FROM User", User.class).list();
        } catch (Exception e) {
            throw new RuntimeException("Не удалось получить список пользователей", e);
        }
    }

    @Override
    public void cleanUsersTable() {
        runTransaction("Не удалось удалить пользователей из таблицы", session -> {
            String sql = "TRUNCATE TABLE users";

            session.createNativeQuery(sql).executeUpdate();
        });
    }

    private void runTransaction(String errorMessage, HibernateExecutor hibernateExecutor) {
        Transaction transaction = null;
        try (Session session = Util.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            hibernateExecutor.execute(session);

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException(errorMessage, e);
        }
    }
}
