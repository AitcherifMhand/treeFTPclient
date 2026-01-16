import java.net.ServerSocket;

public abstract class Commands{
        public ServerSocket soc;

        public Commands(ServerSocket soc){
            this.soc=soc;
        }
        public abstract boolean execute();
}