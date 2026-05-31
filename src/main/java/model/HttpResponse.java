package model;

public class HttpResponse {
    private String statusLine;
    private StringBuilder headers;
    private byte[] body;

    public HttpResponse(String statusLine) {
        this.statusLine = statusLine;
        this.headers = new StringBuilder();
    }

    // Factory methods for common responses
    public static HttpResponse ok() {
        return new HttpResponse("HTTP/1.1 200 OK");
    }

    public static HttpResponse created() {
        return new HttpResponse("HTTP/1.1 201 Created");
    }

    public static HttpResponse notFound() {
        return new HttpResponse("HTTP/1.1 404 Not Found");
    }

    public HttpResponse addHeader(String name, String value) {
        headers.append(name).append(": ").append(value).append("\r\n");
        return this;
    }

    // Set body (auto-adds Content-Type and Content-Length)
    public HttpResponse setBody(String body) {
        this.body = body.getBytes();

        addHeader("Content-Length", String.valueOf(body.length()));
        return this;
    }

        public HttpResponse setBody(byte[]  body) {
        this.body = body;

        addHeader("Content-Length", String.valueOf(body.length));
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
    String head = statusLine + "\r\n" + headers.toString() + "\r\n";
    byte[] headBytes = head.getBytes();
    
    byte[] result = new byte[headBytes.length + (body != null ? body.length : 0)];
    System.arraycopy(headBytes, 0, result, 0, headBytes.length);
    if (body != null) {
        System.arraycopy(body, 0, result, headBytes.length, body.length);
    }
    return result;
}
}