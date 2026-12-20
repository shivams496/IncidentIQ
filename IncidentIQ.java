import com.sun.net.httpserver.*;
import java.net.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class IncidentIQ {
  record Request(int index, int demand, int urgency, int age) {}
  static String plan(String data) {
    String[] rows=data.strip().split("\n");
    if(rows.length<2 || rows.length>101) throw new IllegalArgumentException();
    int stock=number(rows[0],99999);
    List<Request> queue=new ArrayList<>();
    for(int i=1;i<rows.length;i++){
      String[] f=rows[i].split(",",-1);
      if(f.length!=3) throw new IllegalArgumentException();
      queue.add(new Request(i-1,number(f[0],9999),number(f[1],2),number(f[2],1440)));
    }
    queue.sort(Comparator.comparingInt(Request::urgency).thenComparingInt(Request::age).reversed());
    StringJoiner out=new StringJoiner(",", "[", "]");
    for(Request r:queue){
      int allocated=Math.min(stock,r.demand);
      stock-=allocated;
      out.add("["+r.index+","+allocated+","+(r.demand-allocated)+"]");
    }
    return out.toString();
  }
  static int number(String s,int max){
    int n=Integer.parseInt(s);
    if(n<0||n>max)throw new IllegalArgumentException();
    return n;
  }
  static void send(HttpExchange e,int status,String type,String body)throws java.io.IOException{
    byte[] b=body.getBytes(StandardCharsets.UTF_8);
    e.getResponseHeaders().set("Content-Type",type+"; charset=utf-8");
    e.getResponseHeaders().set("Cache-Control","no-store");
    e.sendResponseHeaders(status,b.length);
    try(var stream=e.getResponseBody()){stream.write(b);}
  }
  public static void main(String[] args)throws Exception{
    if(args.length>0 && args[0].equals("test")){
      String[][] cases={{"4\n5,0,20\n3,2,10","[[1,3,0],[0,1,4]]"},{"0\n3,1,1","[[0,0,3]]"},{"9\n4,1,3\n3,1,10","[[1,3,0],[0,4,0]]"},{"1\n1,2,10\n1,2,10","[[0,1,0],[1,0,1]]"}};
      for(var c:cases)if(!plan(c[0]).equals(c[1]))throw new AssertionError();
      for(String bad:new String[]{"-1\n3,1,0","2\n4,3,0","1\n2,0","1\n-2,1,3"}){
        try{plan(bad);throw new AssertionError();}catch(IllegalArgumentException ok){}
      }
      System.out.println("8 tests passed");return;
    }
    String html=Files.readString(Path.of("index.html")).replace("RUNTIME_NAME",System.getProperty("java.vendor.version",System.getProperty("java.vendor")));
    var server=HttpServer.create(new InetSocketAddress("127.0.0.1",8787),0);
    server.createContext("/",e->{
      if(e.getRequestURI().getPath().equals("/"))send(e,200,"text/html",html);
      else if(e.getRequestURI().getPath().equals("/plan")&&e.getRequestMethod().equals("POST")){
        try{
          byte[] b=e.getRequestBody().readNBytes(8193);
          if(b.length>8192)throw new IllegalArgumentException();
          send(e,200,"application/json",plan(new String(b,StandardCharsets.UTF_8)));
        }catch(IllegalArgumentException err){send(e,400,"text/plain","Invalid request");}
      }else send(e,404,"text/plain","Not found");
    });
    server.start();
    System.out.println("Open http://127.0.0.1:8787");
  }
}
