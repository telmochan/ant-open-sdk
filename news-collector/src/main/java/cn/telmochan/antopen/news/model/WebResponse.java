package cn.telmochan.antopen.news.model;

public class WebResponse<T> {

    private boolean success;
    private String message;
    private T data;

    public static <T> WebResponse<T> ok(T data) {
        WebResponse<T> response = new WebResponse<>();
        response.setSuccess(true);
        response.setMessage("success");
        response.setData(data);
        return response;
    }

    public static <T> WebResponse<T> ok() {
        return ok(null);
    }

    public static <T> WebResponse<T> fail(String message) {
        WebResponse<T> response = new WebResponse<>();
        response.setSuccess(false);
        response.setMessage(message);
        return response;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
