

import controller.LoginController;
import controller.OverviewController;
import javafx.stage.Stage;
import services.UserService;
import util.ServiceFactory;
import util.Session;
import util.ViewLoader;

import java.net.MalformedURLException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;

public class Server {

    public static void main(String[] args) throws RemoteException, MalformedURLException, NotBoundException {
        // Initialize services
        System.setProperty("java.rmi.server.hostname", "127.0.0.1");
        LocateRegistry.createRegistry(1099); // Start RMI registry on port 1099
        ServiceFactory.initServer(); // Use local mode with mocks

        System.out.println("Starting server...");

    }

}