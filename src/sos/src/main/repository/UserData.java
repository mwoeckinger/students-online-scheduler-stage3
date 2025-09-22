package repository;

import model.User;

public interface UserData {
    User getUserWithCredentials(String username, String password) throws Exception;
    User getUserInfoByName(String username) throws Exception;
    void createUser(User user) throws Exception;
    boolean userNameExists(String username) throws Exception;
    boolean emailExists(String email) throws Exception;
    User getUserInfoByMail(String email);
}
