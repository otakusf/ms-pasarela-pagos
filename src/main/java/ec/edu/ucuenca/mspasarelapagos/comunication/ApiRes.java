package ec.edu.ucuenca.mspasarelapagos.comunication;

public class ApiRes {
    private String status;
    private String message;
    private Object objeto;

    public ApiRes(String status, String message, Object objeto) {
        this.status = status;
        this.message = message;
        this.objeto = objeto;
    }

    public ApiRes() {
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getObjeto() {
        return objeto;
    }

    public void setObjeto(Object objeto) {
        this.objeto = objeto;
    }
}
