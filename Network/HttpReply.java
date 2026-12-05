package toolbox.Network;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import toolbox.Byteable;

public class HttpReply implements Byteable{
    private int status;
    private String reason;
    private String version;

    private Map<String,String> headers=new HashMap<>();

    private byte[] body;

    public static HttpReply parse(String request) throws HTTPException{
        HttpReply http = new HttpReply();

        // Find where the headers end
        int split = request.indexOf("\r\n\r\n");
        if (split == -1)
            throw new HTTPException("Missing header terminator.");

        String headerPart = request.substring(0, split);
        String bodyPart = request.substring(split + 4);

        // Break headers into lines
        String[] lines = headerPart.split("\r\n");

        if (lines.length == 0)
            throw new HTTPException("Missing request line.");

        // Parse request line
            String[] first = lines[0].split(" ", 3);

        if (first.length != 3)
            throw new HTTPException("Malformed request line.");

        http.version = first[0];
        http.status = Integer.parseInt(first[1]);
        http.reason = first[2];

        // Parse headers
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i];

            int colon = line.indexOf(':');
            if (colon == -1)
                continue; // or throw an exception

            String key = line.substring(0, colon).trim();
            String value = line.substring(colon + 1).trim();

            http.headers.put(key, value);
        }

        http.body = bodyPart.getBytes(StandardCharsets.ISO_8859_1);

        return http;
    }

    @Override
    public byte[] toBytes() {
        return toString().getBytes();
    }
    @Override
    public String toString(){
        StringBuilder stoof=new StringBuilder();
        for(String s:headers.keySet()){
            stoof.append(s+":"+headers.get(s)+"\r\n");
        }
        return version+" "+status+" "+reason+"\r\n"+stoof.toString()+"\r\n"+new String(body);
    }
    public HttpReply addHeader(String key, String val){
        headers.put(key, val);
        return this;
    }
    public HttpReply clearHeader(String key){
        headers.remove(key);
        return this;
    }
    public HttpReply setStatus(int status){
        this.status=status;
        return this;
    }
    public HttpReply setReason(String reason){
        this.reason=reason;
        return this;
    }
    public HttpReply setVersion(String version){
        this.version=version;
        return this;
    }
    public HttpReply setBody(byte[] body){
        this.body=body.clone();
        return this;
    }
    public byte[] readBody(){
        return this.body.clone();
    }
    public byte[] getBody(){
        return body;
    }
    public String getHeaderValue(String property){
        return headers.get(property);
    }
    public String getVersion(){
        return version;
    }
    public String getReason(){
        return reason;
    }
    public int getStatus(){
        return status;
    }
    
}
