import java.net.ServerSocket;

public abstract class commands{
        public ServerSocket soc;

        public commands(ServerSocket soc){
            this.soc=soc;
        }
        public abstract boolean execute();
}