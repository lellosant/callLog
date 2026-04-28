package com.lellosant.registrochiamate;

public class CallRecord {
    private int id;
    private String number;
    private String name;
    private int type;
    private long date;
    private int duration;

    public CallRecord(int id, String number, String name, int type, long date, int duration) {
        this.id = id;
        this.number = number;
        this.name = name;
        this.type = type;
        this.date = date;
        this.duration = duration;
    }

    public int getId() { return id; }
    public String getNumber() { return number; }
    public String getName() { return name; }
    public int getType() { return type; }
    public long getDate() { return date; }
    public int getDuration() { return duration; }
}
