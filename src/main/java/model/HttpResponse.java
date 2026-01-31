package model;

public class HttpResponse {
    private String statusLine;
    private StringBuilder headers;
    private String body;

    public HttpResponse(String statusLine) {
        this.statusLine = statusLine;
        this.headers = new StringBuilder();
        this.body = "";
    }

    // Factory methods for common responses
    public static HttpResponse ok() {
        return new HttpResponse("HTTP/1.1 200 OK");
    }

    public static HttpResponse notFound() {
        return new HttpResponse("HTTP/1.1 404 Not Found");
    }

    // Add header
    public HttpResponse addHeader(String name, String value) {
        headers.append(name).append(": ").append(value).append("\r\n");
        return this;
    }

    // Set body (auto-adds Content-Type and Content-Length)
    public HttpResponse setBody(String body) {
        this.body = body;
        addHeader("Content-Type", "text/plain");
        addHeader("Content-Length", String.valueOf(body.length()));
        return this;
    }

    // Convert to string to send
    public String build() {
        return statusLine + "\r\n" + 
               headers.toString() + 
               "\r\n" + 
               body;
    }

    public byte[] toBytes() {
        return build().getBytes();
    }
}