package services;

import model.User;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface UserService extends Remote {
    String getFirstName(String username) throws RemoteException;
    String getLastName(String username) throws RemoteException;
    String getEmail(String username) throws RemoteException;
    String getFullName(String username) throws RemoteException;
    boolean isValidUserByMail(String email) throws RemoteException;
    String getUserNameByEmail(String email) throws RemoteException;
     User login(String username, String password) throws RemoteException;
     boolean register(User newUser) throws RemoteException;
//    public void logout(String username) throws RemoteException;
//    public boolean isAuthenticated() throws RemoteException;
}