package toolbox.Network;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import java.net.InetAddress;
import java.net.Socket;

import javax.net.ssl.SSLSocketFactory;

import toolbox.Byteable;

public class TCPClient implements Closeable {
    private Socket socket;
    private InputStream in;
    private OutputStream out;
    private boolean isOpen;
    //private InputStream pubIn;
    public TCPClient connectSecure(InetAddress address, int port) throws IOException{
        socket=SSLSocketFactory.getDefault().createSocket(address, port);
        return connect(socket);
    }
    public TCPClient connect(InetAddress address, int port) throws IOException {
        socket = new Socket(address, port);
        return connect(socket);
    }
    public TCPClient connect(Socket s) throws IOException{
        isOpen=true;
        socket=s;
        in=socket.getInputStream();
        
        out=socket.getOutputStream();
        return this;
        
    }
    public InetAddress getInetAddress(){
        return socket.getInetAddress();
    }
    public InetAddress getLocalAddress(){
        return socket.getLocalAddress();
    }
    public int getPort(){
        return socket.getPort();
    }
    public int getLocalPort(){
        return socket.getPort();
    }
    public OutputStream receiveOutputStream(){
        return out;
    }
    public Socket getSocket(){
        return socket;
    }
    

    public InputStream receiveStream(){
        return in;
    }

    public int read() throws IOException{
        return in.read();
    }

    public byte[] readNbytes(int n) throws IOException{
        return in.readNBytes(n);
    }


    // Send a packet to a server (or any address/port)
    public void sendPacket(byte[] data) throws IOException {
        out.write(data);
        out.flush();
    }
    public void sendPacket(String dataString) throws IOException{
        out.write(dataString.getBytes());
        out.flush();
    }
    public void sendPacket(Byteable b) throws IOException{
        out.write(b.toBytes());
        out.flush();
    }

    public void close() throws IOException{
        socket.close();
        isOpen=false;
    }
    public boolean isOpen(){
        return isOpen;
    }

    public void forward(TCPClient other) throws IOException{
        in.transferTo(other.out);
    }
    public void forward(OutputStream out) throws IOException{
        in.transferTo(out);
    }

    
    @Override
    public String toString() {
        return "client:"+socket.getPort()+"@"+socket.getInetAddress();
    }
}

