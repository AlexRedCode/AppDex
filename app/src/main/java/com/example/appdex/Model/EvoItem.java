package com.example.appdex.Model;

public class EvoItem {
    String from;
    String method;
    String to;

    String imgObj;
    String imgPreEvo;
    String imgEvo;

    public EvoItem(String from, String method, String to) {
        this.from = from;
        this.method = method;
        this.to = to;
    }
    public EvoItem() {
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getImgObj(){
        return imgObj;
    }
    public void setImgObj(String img){
        imgObj = img;
    }

    public String getImgPreEvo() {
        return imgPreEvo;
    }

    public void setImgPreEvo(String imgPreEvo) {
        this.imgPreEvo = imgPreEvo;
    }

    public String getImgEvo() {
        return imgEvo;
    }

    public void setImgEvo(String imgEvo) {
        this.imgEvo = imgEvo;
    }

    public void setFrom(String from) {
        this.from=from;
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to=to;
    }
}

