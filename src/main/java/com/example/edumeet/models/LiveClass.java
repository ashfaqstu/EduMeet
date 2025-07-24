package com.example.edumeet.models;

public class LiveClass {
    private String liveClassId;
    private ScheduledClass scheduledClass;
    private String teacherIp;
    private int teacherVideoPort;
    private int teacherAudioPort;
    private int teacherScreenPort;

    public LiveClass(String liveClassId) {
        this.liveClassId = liveClassId;
    }

    public String getLiveClassId() {
        return liveClassId;
    }

    public void setLiveClassId(String liveClassId) {
        this.liveClassId = liveClassId;
    }

    public ScheduledClass getScheduledClass() {
        return scheduledClass;
    }

    public void setScheduledClass(ScheduledClass scheduledClass) {
        this.scheduledClass = scheduledClass;
    }

    public String getTeacherIp() {
        return teacherIp;
    }

    public void setTeacherIp(String teacherIp) {
        this.teacherIp = teacherIp;
    }

    public int getTeacherVideoPort() {
        return teacherVideoPort;
    }

    public void setTeacherVideoPort(int teacherVideoPort) {
        this.teacherVideoPort = teacherVideoPort;
    }

    public int getTeacherAudioPort() {
        return teacherAudioPort;
    }

    public void setTeacherAudioPort(int teacherAudioPort) {
        this.teacherAudioPort = teacherAudioPort;
    }

    public int getTeacherScreenPort() {
        return teacherScreenPort;
    }

    public void setTeacherScreenPort(int teacherScreenPort) {
        this.teacherScreenPort = teacherScreenPort;
    }

    
}
