package com.example.mcp.dto;

public class McpResponse {
    private String jsonrpc = "2.0";
    private Object result;
    private Error error;
    private String id;

    public static class Error {
        private int code;
        private String message;

        public Error() {}
        public Error(int code, String message) {
            this.code = code;
            this.message = message;
        }

        public int getCode() { return code; }
        public void setCode(int code) { this.code = code; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }

    public String getJsonrpc() { return jsonrpc; }
    public void setJsonrpc(String jsonrpc) { this.jsonrpc = jsonrpc; }
    public Object getResult() { return result; }
    public void setResult(Object result) { this.result = result; }
    public Error getError() { return error; }
    public void setError(Error error) { this.error = error; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
}