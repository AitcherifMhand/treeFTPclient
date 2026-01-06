import java.io.InputStream;
import java.net.ServerSocket;

public class ServerMain{

    public void main(String[] args){
        String IP_ADDRESS = args[0];
        ServerSocket soc = new ServerSocket(2453);
        InputStream soInputStream = soc.accept();
        soc.close();

    }
}