package com.example.appdex.Model;


public class Pokemon {
    private int national;
    private String name;
    private int gen;

    private String release;
    private String urlImg;
    private String type1;
    private String type2;

    private String specie;
    private double heigth;
    private double weigth;
    private String gender;
    private int catchRating;
    private String eggGroup;
    private int hp;
    private int atk;
    private int def;
    private int atkSp;
    private int defSp;
    private int vel;

    private String forma;

    private String urlShiny;


    public Pokemon() {} // constructor vacío requerido por Firebase

    public Pokemon(int national, String name, int gen) {
        this.national = national;
        this.name = name;
        this.gen = gen;
    }

    public int getNational() { return national; }
    public String getName() { return name; }

    public void setName(String name){
        this.name = name;
    }
    public int getGen() { return gen; }

    public String getUrlImg() {
        return urlImg;
    }

    public void setUrlImg(String urlImg) {
        this.urlImg = urlImg;
    }
    public String getType1() { return type1; }
    public void setType1(String type) { this.type1 = type; }
    public String getType2() { return type2; }
    public void setType2(String type) { this.type2 = type; }

    public String getSpecie() {
        return specie;
    }

    public void setSpecie(String specie) {
        this.specie = specie;
    }

    public double getHeigth() {
        return heigth;
    }

    public void setHeigth(double heigth) {
        this.heigth = heigth;
    }

    public double getWeigth() {
        return weigth;
    }

    public void setWeigth(double weigth) {
        this.weigth = weigth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public int getCatchRating() {
        return catchRating;
    }

    public void setCatchRating(int catchRating) {
        this.catchRating = catchRating;
    }

    public String getEggGroup() {
        return eggGroup;
    }

    public void setEggGroup(String eggGroup) {
        this.eggGroup = eggGroup;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }

    public int getAtk() {
        return atk;
    }

    public void setAtk(int atk) {
        this.atk = atk;
    }

    public int getDef() {
        return def;
    }

    public void setDef(int def) {
        this.def = def;
    }

    public int getAtkSp() {
        return atkSp;
    }

    public void setAtkSp(int atkSp) {
        this.atkSp = atkSp;
    }

    public int getDefSp() {
        return defSp;
    }

    public void setDefSp(int defSp) {
        this.defSp = defSp;
    }

    public int getVel() {
        return vel;
    }

    public void setVel(int vel) {
        this.vel = vel;
    }

    public String getUrlShiny() {
        return urlShiny;
    }

    public void setUrlShiny(String urlShiny) {
        this.urlShiny = urlShiny;
    }

    public void setGen(int gen) {
        this.gen = gen;
    }

    public String getRelease() {
        return release;
    }

    public void setRelease(String release) {
        this.release = release;
    }

    public String getForma() {
        return forma;
    }

    public void setForma(String forma) {
        this.forma = forma;
    }

    @Override
    public String toString() {
        return "Pokemon{" +
                "national=" + national +
                ", name='" + name + '\'' +
                ", gen=" + gen +
                ", release='" + release + '\'' +
                ", urlImg='" + urlImg + '\'' +
                ", type1='" + type1 + '\'' +
                ", type2='" + type2 + '\'' +
                ", specie='" + specie + '\'' +
                ", heigth=" + heigth +
                ", weigth=" + weigth +
                ", gender='" + gender + '\'' +
                ", catchRating=" + catchRating +
                ", eggGroup='" + eggGroup + '\'' +
                ", hp=" + hp +
                ", atk=" + atk +
                ", def=" + def +
                ", atkSp=" + atkSp +
                ", defSp=" + defSp +
                ", vel=" + vel +
                ", forma='" + forma + '\'' +
                ", urlShiny='" + urlShiny + '\'' +
                '}';
    }
}

