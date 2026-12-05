package toolbox.Network;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import toolbox.Byteable;

import java.util.Map.Entry;

public class HttpRequest implements Byteable{
    private String method;
    private String path;
    private String version;
    

    private Map<String,String> headers=new HashMap<>();

    private byte[] body;

    public static HttpRequest parse(String request) throws HTTPException{
        String splitter=(request.contains("\r\n")?"\r\n":"\n");//so that you can write the http directly as a string and have little problem
        HttpRequest http = new HttpRequest();

        // Find where the headers end
        int split = request.indexOf(splitter+splitter);
        if (split == -1)
            throw new HTTPException("Missing header terminator.");

        String headerPart = request.substring(0, split);
        String bodyPart = request.substring(split + 4);

        // Break headers into lines
        String[] lines = headerPart.split(splitter);

        if (lines.length == 0)
            throw new HTTPException("Missing request line.");

        // Parse request line
            String[] first = lines[0].split(" ", 3);

        if (first.length != 3)
            throw new HTTPException("Malformed request line.");

        http.method = first[0];
        http.path = first[1];
        http.version = first[2];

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
    public String toString(){
        StringBuilder stoof=new StringBuilder();
        for(String s:headers.keySet()){
            stoof.append(s+":"+headers.get(s)+"\r\n");
        }
        return method+" "+path+" "+version+"\r\n"+stoof.toString()+"\r\n"+new String(body);
        
    }

    public String getMethod(){
        return method;
    }
    public HttpRequest setMethod(String method){
        this.method=method;
        return this;
    }
    public String getPath(){
        return path;
    }
    public HttpRequest setPath(String path){
        this.path=path;
        return this;
    }
    public String getVersion(){
        return version;
    }
    public HttpRequest setVersion(String version){
        this.version=version;
        return this;
    }
    public String getHeaderValue(String property){
        return headers.get(property);
    }
    public HttpRequest putHeaderValue(String property,String value){
        headers.put(property, value);
        return this;
    }
    public byte[] getBody(){
        return body;
    }
    public HttpRequest setBody(byte[] body){
        this.body=body.clone();
        return this;

    }
    public HttpRequest setBody(Byteable body){
        this.body=body.toBytes();
        return this;

    }
    public HttpRequest setBody(String body){
        this.body=body.getBytes();
        return this;

    }
    
    
    @Override
    public byte[] toBytes() {
        return toString().getBytes();
    }
}
